import type { PlanEintrag, Studienverlaufsplan } from '../dataProvider'

/** Freies Modul in der rechten Liste. */
export interface FreiesModul {
  id: number
  titel: string
  credits: number
}

export type Art = PlanEintrag['art']

/**
 * IDs für dnd-kit:
 * - ziehbar: `modul-<id>` (Liste), `karte-<zuordnungId>` (Raster)
 * - Ablageziele: `semester-<n>`, `karte-<zuordnungId>` (vor diese Karte), `liste`
 */
export const modulDragId = (id: number) => `modul-${id}`
export const karteDragId = (zuordnungId: number) => `karte-${zuordnungId}`
export const semesterDropId = (semester: number) => `semester-${semester}`
export const LISTE = 'liste'

function zerlege(id: string): { typ: string; nr: number } | null {
  const m = /^(modul|karte|semester)-(\d+)$/.exec(id)
  return m ? { typ: m[1], nr: Number(m[2]) } : null
}

export type Aktion =
  | { typ: 'platzieren'; modul: FreiesModul; semester: number; position: number }
  | { typ: 'verschieben'; karte: PlanEintrag; semester: number; position: number }
  | { typ: 'entfernen'; karte: PlanEintrag }

function finde(plan: Studienverlaufsplan, zuordnungId: number) {
  for (const s of plan.semester) {
    const index = s.module.findIndex((k) => k.zuordnungId === zuordnungId)
    if (index >= 0) return { semester: s.studiensemester, index, karte: s.module[index] }
  }
  return null
}

/** Übersetzt ein Drag-Ende in eine Aktion; null, wenn nichts zu tun ist. */
export function aktionFuerDrop(
  plan: Studienverlaufsplan,
  freie: FreiesModul[],
  activeId: string,
  overId: string | null,
): Aktion | null {
  if (!overId) return null
  const quelle = zerlege(activeId)
  if (!quelle) return null

  if (overId === LISTE) {
    if (quelle.typ !== 'karte') return null
    const alt = finde(plan, quelle.nr)
    return alt ? { typ: 'entfernen', karte: alt.karte } : null
  }

  const ziel = zerlege(overId)
  if (!ziel) return null
  let semester: number
  let vorKarte: number | null = null
  if (ziel.typ === 'semester') {
    semester = ziel.nr
  } else if (ziel.typ === 'karte') {
    const z = finde(plan, ziel.nr)
    if (!z) return null
    semester = z.semester
    vorKarte = ziel.nr
  } else {
    return null
  }
  // Karten des Zielsemesters ohne die gezogene Karte selbst
  const andere = (plan.semester.find((s) => s.studiensemester === semester)?.module ?? []).filter(
    (k) => !(quelle.typ === 'karte' && k.zuordnungId === quelle.nr),
  )
  const position = vorKarte === null ? andere.length : Math.max(0, andere.findIndex((k) => k.zuordnungId === vorKarte))

  if (quelle.typ === 'modul') {
    const modul = freie.find((m) => m.id === quelle.nr)
    return modul ? { typ: 'platzieren', modul, semester, position } : null
  }
  const alt = finde(plan, quelle.nr)
  if (!alt) return null
  if (vorKarte === quelle.nr) return null // auf sich selbst abgelegt
  if (alt.semester === semester && alt.index === position) return null
  return { typ: 'verschieben', karte: alt.karte, semester, position }
}

function ohneKarte(plan: Studienverlaufsplan, zuordnungId: number): Studienverlaufsplan {
  return {
    ...plan,
    semester: plan.semester.map((s) => ({ ...s, module: s.module.filter((k) => k.zuordnungId !== zuordnungId) })),
  }
}

function mitKarte(plan: Studienverlaufsplan, karte: PlanEintrag, semester: number, position: number): Studienverlaufsplan {
  return {
    ...plan,
    semester: plan.semester.map((s) => {
      if (s.studiensemester !== semester) return s
      const module = [...s.module]
      module.splice(position, 0, karte)
      return { ...s, module }
    }),
  }
}

/** Sofort sichtbarer Zustand nach der Aktion, bevor die Antwort der API da ist. */
export function wendeAn(
  plan: Studienverlaufsplan,
  freie: FreiesModul[],
  aktion: Aktion,
): { plan: Studienverlaufsplan; freie: FreiesModul[] } {
  switch (aktion.typ) {
    case 'platzieren': {
      const { modul } = aktion
      const karte: PlanEintrag = {
        zuordnungId: -modul.id, // vorläufig, bis die API antwortet
        modulId: modul.id,
        titel: modul.titel,
        credits: modul.credits,
        art: 'PFLICHT',
        studienrichtung: null,
        notengewicht: 0,
      }
      return {
        plan: mitKarte(plan, karte, aktion.semester, aktion.position),
        freie: freie.filter((m) => m.id !== modul.id),
      }
    }
    case 'verschieben':
      return {
        plan: mitKarte(ohneKarte(plan, aktion.karte.zuordnungId), aktion.karte, aktion.semester, aktion.position),
        freie,
      }
    case 'entfernen': {
      const { karte } = aktion
      return {
        plan: ohneKarte(plan, karte.zuordnungId),
        freie: [...freie, { id: karte.modulId, titel: karte.titel, credits: karte.credits }],
      }
    }
  }
}

/** Körper für POST und PUT /modulzuordnungen. */
export function zuordnungEingabe(
  handbuchId: number,
  modulId: number,
  semester: number,
  art: Art,
  studienrichtung: string | null,
  position: number,
) {
  return { handbuchId, modulId, studiensemester: semester, art, studienrichtung, position }
}
