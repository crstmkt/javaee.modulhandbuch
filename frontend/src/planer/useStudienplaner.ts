import { useCallback, useEffect, useState } from 'react'
import type { RaRecord } from 'react-admin'
import type { ModulhandbuchDataProvider, PlanEintrag, Studienverlaufsplan } from '../dataProvider'
import { aktionFuerDrop, wendeAn, zuordnungEingabe } from './logik'
import type { Aktion, Art, FreiesModul } from './logik'

export interface Handbuch extends RaRecord {
  studiengangId: number
  version: string
  pruefungsordnung?: string | null
  gueltigAb?: string | null
  status: 'ENTWURF' | 'VEROEFFENTLICHT'
  anzahlSemester: number
  maxCreditsProSemester: number
}

const meldungAus = (fehler: unknown) =>
  fehler instanceof Error && fehler.message ? fehler.message : 'Die Änderung konnte nicht gespeichert werden.'

/**
 * Zustand des Studienplaners (FA-10). Jede Aktion wird sofort angezeigt und sofort per API gespeichert.
 * Lehnt die API ab (z. B. 409), springt die Ansicht auf den alten Zustand zurück und die Meldung wird gesetzt.
 */
export function useStudienplaner(handbuchId: number, dp: ModulhandbuchDataProvider) {
  const [handbuch, setHandbuch] = useState<Handbuch | null>(null)
  const [plan, setPlan] = useState<Studienverlaufsplan | null>(null)
  const [freie, setFreie] = useState<FreiesModul[]>([])
  const [suche, setSuche] = useState('')
  const [meldung, setMeldung] = useState<string | null>(null)

  // Laden ohne Zustandsänderung; die Effekte setzen den Zustand erst in then()
  const holeFreie = useCallback(
    async (q: string): Promise<FreiesModul[]> => {
      const { data } = await dp.getList<FreiesModul & RaRecord>('module', {
        pagination: { page: 1, perPage: 200 },
        sort: { field: 'titel', order: 'ASC' },
        filter: { nichtInHandbuch: handbuchId, q },
      })
      return data.map(({ id, titel, credits }) => ({ id: Number(id), titel, credits }))
    },
    [dp, handbuchId],
  )

  const holePlan = useCallback(
    () => Promise.all([dp.getOne<Handbuch>('modulhandbuecher', { id: handbuchId }), dp.studienverlaufsplan(handbuchId)]),
    [dp, handbuchId],
  )

  useEffect(() => {
    holePlan()
      .then(([h, p]) => {
        setHandbuch(h.data)
        setPlan(p)
      })
      .catch((e) => setMeldung(meldungAus(e)))
  }, [holePlan])

  useEffect(() => {
    holeFreie(suche)
      .then(setFreie)
      .catch((e) => setMeldung(meldungAus(e)))
  }, [holeFreie, suche])

  /** Nach erfolgreichem Speichern den Stand des Servers übernehmen. */
  const lade = async () => {
    const [[h, p], f] = await Promise.all([holePlan(), holeFreie(suche)])
    setHandbuch(h.data)
    setPlan(p)
    setFreie(f)
  }

  async function speichere(aktion: Aktion) {
    switch (aktion.typ) {
      case 'platzieren':
        await dp.create('modulzuordnungen', {
          data: zuordnungEingabe(handbuchId, aktion.modul.id, aktion.semester, 'PFLICHT', null, aktion.position),
        })
        return
      case 'verschieben': {
        const k = aktion.karte
        await dp.update('modulzuordnungen', {
          id: k.zuordnungId,
          data: zuordnungEingabe(handbuchId, k.modulId, aktion.semester, k.art, k.studienrichtung, aktion.position),
          previousData: { id: k.zuordnungId },
        })
        return
      }
      case 'entfernen':
        await dp.delete('modulzuordnungen', { id: aktion.karte.zuordnungId, previousData: { id: aktion.karte.zuordnungId } })
        return
    }
  }

  /** Drag-Ende aus dnd-kit: Aktion bestimmen, sofort anzeigen, speichern, bei Fehler zurückspringen. */
  async function ablegen(activeId: string, overId: string | null) {
    if (!plan) return
    const aktion = aktionFuerDrop(plan, freie, activeId, overId)
    if (!aktion) return
    const vorher = { plan, freie }
    const nachher = wendeAn(plan, freie, aktion)
    setPlan(nachher.plan)
    setFreie(nachher.freie)
    setMeldung(null)
    try {
      await speichere(aktion)
    } catch (e) {
      setPlan(vorher.plan)
      setFreie(vorher.freie)
      setMeldung(meldungAus(e))
      return
    }
    await lade().catch((e) => setMeldung(meldungAus(e)))
  }

  /** Art und Studienrichtung an einer Karte ändern (PUT /modulzuordnungen/{id}). */
  async function aendereKarte(karte: PlanEintrag, art: Art, studienrichtung: string | null) {
    if (!plan) return
    const semester = plan.semester.find((s) => s.module.some((k) => k.zuordnungId === karte.zuordnungId))
    if (!semester) return
    const position = semester.module.findIndex((k) => k.zuordnungId === karte.zuordnungId)
    setMeldung(null)
    try {
      await dp.update('modulzuordnungen', {
        id: karte.zuordnungId,
        data: zuordnungEingabe(handbuchId, karte.modulId, semester.studiensemester, art, studienrichtung, position),
        previousData: { id: karte.zuordnungId },
      })
    } catch (e) {
      setMeldung(meldungAus(e))
      return
    }
    await lade().catch((e) => setMeldung(meldungAus(e)))
  }

  /** Semesteranzahl und Credit-Maximum des Handbuchs ändern; 409 beim Senken der Semesteranzahl wird angezeigt. */
  async function aendereRaster(anzahlSemester: number, maxCreditsProSemester: number) {
    if (!handbuch) return
    setMeldung(null)
    try {
      const eingabe = {
        studiengangId: handbuch.studiengangId,
        version: handbuch.version,
        pruefungsordnung: handbuch.pruefungsordnung ?? null,
        gueltigAb: handbuch.gueltigAb ?? null,
        anzahlSemester,
        maxCreditsProSemester,
      }
      await dp.update('modulhandbuecher', { id: handbuchId, data: eingabe, previousData: handbuch })
    } catch (e) {
      setMeldung(meldungAus(e))
      return
    }
    await lade().catch((e) => setMeldung(meldungAus(e)))
  }

  return {
    handbuch,
    plan,
    freie,
    suche,
    meldung,
    sucheAendern: setSuche,
    ablegen,
    aendereKarte,
    aendereRaster,
    schliesseMeldung: () => setMeldung(null),
  }
}
