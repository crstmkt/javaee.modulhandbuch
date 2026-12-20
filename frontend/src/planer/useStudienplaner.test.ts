// @vitest-environment jsdom
import { act, renderHook, waitFor } from '@testing-library/react'
import { HttpError } from 'react-admin'
import { describe, expect, it } from 'vitest'
import { LISTE, karteDragId, modulDragId, semesterDropId } from './logik'
import { mockDp } from './testdaten'
import { useStudienplaner } from './useStudienplaner'

async function setup() {
  const dp = mockDp()
  const hook = renderHook(() => useStudienplaner(1, dp))
  await waitFor(() => expect(hook.result.current.plan).not.toBeNull())
  await waitFor(() => expect(hook.result.current.freie).toHaveLength(2))
  dp.studienverlaufsplan.mockClear()
  return { dp, hook }
}

const titel = (r: { current: ReturnType<typeof useStudienplaner> }, s: number) =>
  r.current.plan!.semester[s - 1].module.map((k) => k.titel)

describe('useStudienplaner', () => {
  it('lädt Handbuch, Plan und nur freie Module des Handbuchs', async () => {
    const { dp, hook } = await setup()
    expect(hook.result.current.handbuch?.anzahlSemester).toBe(3)
    expect(dp.getList).toHaveBeenCalledWith('module', expect.objectContaining({ filter: { nichtInHandbuch: 1, q: '' } }))
  })

  it('Suche filtert die Liste über q', async () => {
    const { dp, hook } = await setup()
    act(() => hook.result.current.sucheAendern('künst'))
    await waitFor(() =>
      expect(dp.getList).toHaveBeenLastCalledWith('module', expect.objectContaining({ filter: { nichtInHandbuch: 1, q: 'künst' } })),
    )
  })

  it('ablegen aus der Liste: POST /modulzuordnungen mit Semester und Position', async () => {
    const { dp, hook } = await setup()
    await act(() => hook.result.current.ablegen(modulDragId(4), semesterDropId(2)))
    expect(dp.create).toHaveBeenCalledWith('modulzuordnungen', {
      data: { handbuchId: 1, modulId: 4, studiensemester: 2, art: 'PFLICHT', studienrichtung: null, position: 1 },
    })
    expect(dp.studienverlaufsplan).toHaveBeenCalled() // Stand des Servers neu geladen
  })

  it('zwischen Semestern verschieben: PUT mit neuem Semester', async () => {
    const { dp, hook } = await setup()
    await act(() => hook.result.current.ablegen(karteDragId(12), semesterDropId(3)))
    expect(dp.update).toHaveBeenCalledWith('modulzuordnungen', expect.objectContaining({
      id: 12,
      data: { handbuchId: 1, modulId: 3, studiensemester: 3, art: 'PFLICHT', studienrichtung: null, position: 0 },
    }))
  })

  it('innerhalb eines Semesters umsortieren: PUT mit neuer Position', async () => {
    const { dp, hook } = await setup()
    await act(() => hook.result.current.ablegen(karteDragId(11), karteDragId(10)))
    expect(dp.update).toHaveBeenCalledWith('modulzuordnungen', expect.objectContaining({
      id: 11,
      data: expect.objectContaining({ studiensemester: 1, position: 0 }),
    }))
  })

  it('zurück in die Liste: DELETE /modulzuordnungen/{id}', async () => {
    const { dp, hook } = await setup()
    await act(() => hook.result.current.ablegen(karteDragId(10), LISTE))
    expect(dp.delete).toHaveBeenCalledWith('modulzuordnungen', expect.objectContaining({ id: 10 }))
  })

  it('ohne Wirkung kein API-Aufruf', async () => {
    const { dp, hook } = await setup()
    await act(() => hook.result.current.ablegen(karteDragId(11), semesterDropId(1)))
    expect(dp.create).not.toHaveBeenCalled()
    expect(dp.update).not.toHaveBeenCalled()
    expect(dp.delete).not.toHaveBeenCalled()
  })

  it('bei 409 springt die Karte zurück und die Meldung wird angezeigt', async () => {
    const { dp, hook } = await setup()
    dp.update.mockRejectedValueOnce(new HttpError('In Semester 1 sind höchstens 2 Module erlaubt.', 409, {}))

    await act(() => hook.result.current.ablegen(karteDragId(12), semesterDropId(1)))

    expect(titel(hook.result, 1)).toEqual(['Mathematik 1', 'Programmierung 1'])
    expect(titel(hook.result, 2)).toEqual(['Datenbanken'])
    expect(hook.result.current.meldung).toBe('In Semester 1 sind höchstens 2 Module erlaubt.')
    expect(dp.studienverlaufsplan).not.toHaveBeenCalled()
  })

  it('bei 409 nach dem Ablegen aus der Liste bleibt das Modul in der Liste', async () => {
    const { dp, hook } = await setup()
    dp.create.mockRejectedValueOnce(new HttpError('Das Modulhandbuch ist veröffentlicht und kann nicht mehr geändert werden.', 409, {}))

    await act(() => hook.result.current.ablegen(modulDragId(4), semesterDropId(3)))

    expect(titel(hook.result, 3)).toEqual([])
    expect(hook.result.current.freie.map((m) => m.id)).toEqual([4, 5])
    expect(hook.result.current.meldung).toMatch(/veröffentlicht/)
  })

  it('Art und Studienrichtung an der Karte: PUT /modulzuordnungen/{id}', async () => {
    const { dp, hook } = await setup()
    const k = hook.result.current.plan!.semester[0].module[1]
    await act(() => hook.result.current.aendereKarte(k, 'WAHLPFLICHT', 'Systemintegration'))
    expect(dp.update).toHaveBeenCalledWith('modulzuordnungen', expect.objectContaining({
      id: 11,
      data: { handbuchId: 1, modulId: 2, studiensemester: 1, art: 'WAHLPFLICHT', studienrichtung: 'Systemintegration', position: 1 },
    }))
  })

  it('Semesteranzahl und Credit-Maximum: PUT /modulhandbuecher/{id} und Raster neu laden', async () => {
    const { dp, hook } = await setup()
    await act(() => hook.result.current.aendereRaster(4, 25))
    expect(dp.update).toHaveBeenCalledWith('modulhandbuecher', expect.objectContaining({
      id: 1,
      data: {
        studiengangId: 7,
        version: 'FPO 2026',
        pruefungsordnung: 'FPO März 2026',
        gueltigAb: '2026-10-01',
        anzahlSemester: 4,
        maxCreditsProSemester: 25,
      },
    }))
    expect(dp.studienverlaufsplan).toHaveBeenCalled()
  })

  it('409 beim Senken der Semesteranzahl unter die Belegung wird angezeigt', async () => {
    const { dp, hook } = await setup()
    dp.update.mockRejectedValueOnce(new HttpError('Semester 2 ist belegt; die Anzahl der Semester kann nicht auf 1 gesenkt werden.', 409, {}))
    await act(() => hook.result.current.aendereRaster(1, 30))
    expect(hook.result.current.meldung).toMatch(/kann nicht auf 1 gesenkt/)
    expect(hook.result.current.handbuch?.anzahlSemester).toBe(3)
  })
})
