import { describe, expect, it } from 'vitest'
import { LISTE, aktionFuerDrop, karteDragId, modulDragId, semesterDropId, wendeAn } from './logik'
import { freie, plan } from './testdaten'

const titel = (p: ReturnType<typeof plan>, s: number) => p.semester[s - 1].module.map((k) => k.titel)

describe('aktionFuerDrop', () => {
  it('Modul aus der Liste auf ein Semester: platzieren am Ende', () => {
    const a = aktionFuerDrop(plan(), freie(), modulDragId(4), semesterDropId(2))
    expect(a).toMatchObject({ typ: 'platzieren', modul: { id: 4 }, semester: 2, position: 1 })
  })

  it('Modul aus der Liste auf eine Karte: vor dieser Karte einfügen', () => {
    const a = aktionFuerDrop(plan(), freie(), modulDragId(4), karteDragId(11))
    expect(a).toMatchObject({ typ: 'platzieren', semester: 1, position: 1 })
  })

  it('Karte in ein anderes Semester: verschieben', () => {
    const a = aktionFuerDrop(plan(), freie(), karteDragId(12), semesterDropId(3))
    expect(a).toMatchObject({ typ: 'verschieben', karte: { zuordnungId: 12 }, semester: 3, position: 0 })
  })

  it('Karte innerhalb des Semesters: neue Position', () => {
    const a = aktionFuerDrop(plan(), freie(), karteDragId(11), karteDragId(10))
    expect(a).toMatchObject({ typ: 'verschieben', karte: { zuordnungId: 11 }, semester: 1, position: 0 })
    expect(aktionFuerDrop(plan(), freie(), karteDragId(10), semesterDropId(1))).toMatchObject({ position: 1 })
  })

  it('Karte auf die Liste: entfernen', () => {
    expect(aktionFuerDrop(plan(), freie(), karteDragId(10), LISTE)).toMatchObject({ typ: 'entfernen', karte: { zuordnungId: 10 } })
  })

  it('ohne Wirkung: kein Ziel, auf sich selbst, an dieselbe Stelle, Listenmodul auf die Liste', () => {
    expect(aktionFuerDrop(plan(), freie(), modulDragId(4), null)).toBeNull()
    expect(aktionFuerDrop(plan(), freie(), karteDragId(10), karteDragId(10))).toBeNull()
    expect(aktionFuerDrop(plan(), freie(), karteDragId(11), semesterDropId(1))).toBeNull()
    expect(aktionFuerDrop(plan(), freie(), modulDragId(4), LISTE)).toBeNull()
  })
})

describe('wendeAn', () => {
  it('platzieren nimmt das Modul aus der Liste und legt eine Karte an', () => {
    const r = wendeAn(plan(), freie(), aktionFuerDrop(plan(), freie(), modulDragId(4), semesterDropId(3))!)
    expect(titel(r.plan, 3)).toEqual(['Künstliche Intelligenz'])
    expect(r.freie.map((m) => m.id)).toEqual([5])
  })

  it('verschieben und entfernen', () => {
    const v = wendeAn(plan(), freie(), aktionFuerDrop(plan(), freie(), karteDragId(11), karteDragId(10))!)
    expect(titel(v.plan, 1)).toEqual(['Programmierung 1', 'Mathematik 1'])
    const e = wendeAn(plan(), freie(), aktionFuerDrop(plan(), freie(), karteDragId(12), LISTE)!)
    expect(titel(e.plan, 2)).toEqual([])
    expect(e.freie.map((m) => m.titel)).toContain('Datenbanken')
  })
})
