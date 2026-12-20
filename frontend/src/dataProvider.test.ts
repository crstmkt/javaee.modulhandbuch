import { describe, expect, it, vi } from 'vitest'
import { createDataProvider } from './dataProvider'

function antwort(body: unknown, status = 200, headers: Record<string, string> = {}) {
  return new Response(body === undefined ? null : JSON.stringify(body), {
    status,
    headers: { 'Content-Type': 'application/json', ...headers },
  })
}

function setup(response: Response) {
  const fetchFn = vi.fn().mockResolvedValue(response)
  return { fetchFn, dp: createDataProvider('/api', fetchFn) }
}

const aufgerufeneUrl = (fetchFn: ReturnType<typeof vi.fn>) => decodeURIComponent(fetchFn.mock.calls[0][0] as string)
const aufgerufeneMethode = (fetchFn: ReturnType<typeof vi.fn>) => (fetchFn.mock.calls[0][1] as RequestInit).method

describe('dataProvider', () => {
  it('getList übersetzt Paginierung (ab 0), Sortierung und Filter und liest X-Total-Count', async () => {
    const { fetchFn, dp } = setup(antwort([{ id: 11 }, { id: 12 }], 200, { 'X-Total-Count': '25' }))
    const result = await dp.getList('module', {
      pagination: { page: 2, perPage: 10 },
      sort: { field: 'titel', order: 'ASC' },
      filter: { q: 'Mathe', nichtInHandbuch: 3 },
    })
    const url = aufgerufeneUrl(fetchFn)
    expect(url.startsWith('/api/module?')).toBe(true)
    const params = new URLSearchParams(url.split('?')[1])
    expect(params.get('page')).toBe('1')
    expect(params.get('size')).toBe('10')
    expect(params.get('sort')).toBe('titel,asc')
    expect(params.get('q')).toBe('Mathe')
    expect(params.get('nichtInHandbuch')).toBe('3')
    expect(result.total).toBe(25)
    expect(result.data).toHaveLength(2)
  })

  it('getList lässt leere Filter weg', async () => {
    const { fetchFn, dp } = setup(antwort([], 200, { 'X-Total-Count': '0' }))
    await dp.getList('dozenten', {
      pagination: { page: 1, perPage: 25 },
      sort: { field: 'nachname', order: 'DESC' },
      filter: { q: '' },
    })
    expect(aufgerufeneUrl(fetchFn)).toBe('/api/dozenten?page=0&size=25&sort=nachname,desc')
  })

  it('getMany lädt mehrere Objekte über ids in einem Aufruf', async () => {
    const { fetchFn, dp } = setup(antwort([{ id: 1 }, { id: 2 }, { id: 3 }], 200, { 'X-Total-Count': '3' }))
    const result = await dp.getMany('dozenten', { ids: [1, 2, 3] })
    expect(aufgerufeneUrl(fetchFn)).toBe('/api/dozenten?ids=1,2,3&size=3')
    expect(result.data.map((d) => d.id)).toEqual([1, 2, 3])
  })

  it('getManyReference filtert nach dem Zielfeld', async () => {
    const { fetchFn, dp } = setup(antwort([], 200, { 'X-Total-Count': '0' }))
    await dp.getManyReference('modulzuordnungen', {
      target: 'handbuchId',
      id: 7,
      pagination: { page: 1, perPage: 200 },
      sort: { field: 'studiensemester', order: 'ASC' },
      filter: {},
    })
    const params = new URLSearchParams(aufgerufeneUrl(fetchFn).split('?')[1])
    expect(params.get('handbuchId')).toBe('7')
  })

  it('getOne, create und update nutzen GET, POST und PUT', async () => {
    let s = setup(antwort({ id: 5, name: 'Informatik' }))
    expect((await s.dp.getOne('studiengaenge', { id: 5 })).data.name).toBe('Informatik')
    expect(aufgerufeneUrl(s.fetchFn)).toBe('/api/studiengaenge/5')

    s = setup(antwort({ id: 6, name: 'Neu' }, 201))
    expect((await s.dp.create('studiengaenge', { data: { name: 'Neu' } })).data.id).toBe(6)
    expect(aufgerufeneMethode(s.fetchFn)).toBe('POST')
    expect(aufgerufeneUrl(s.fetchFn)).toBe('/api/studiengaenge')

    s = setup(antwort({ id: 6, name: 'Geändert' }))
    await s.dp.update('studiengaenge', { id: 6, data: { name: 'Geändert' }, previousData: { id: 6 } })
    expect(aufgerufeneMethode(s.fetchFn)).toBe('PUT')
    expect(aufgerufeneUrl(s.fetchFn)).toBe('/api/studiengaenge/6')
  })

  it('delete liefert das gelöschte Objekt aus der Antwort', async () => {
    const { fetchFn, dp } = setup(antwort({ id: 9, nachname: 'Müller' }))
    const result = await dp.delete('dozenten', { id: 9 })
    expect(aufgerufeneMethode(fetchFn)).toBe('DELETE')
    expect(result.data).toEqual({ id: 9, nachname: 'Müller' })
  })

  it('wirft bei Fehlern die meldung aus dem Fehlerschema mit Status und Feldfehlern', async () => {
    const { dp } = setup(antwort({ status: 400, meldung: 'Ungültige Eingabe.', felder: { titel: 'darf nicht leer sein' } }, 400))
    await expect(dp.create('module', { data: {} })).rejects.toMatchObject({
      message: 'Ungültige Eingabe.',
      status: 400,
      body: { errors: { titel: 'darf nicht leer sein' } },
    })
  })

  it('übernimmt die Konfliktmeldung bei 409', async () => {
    const { dp } = setup(antwort({ status: 409, meldung: 'In Semester 3 sind höchstens 6 Module erlaubt.' }, 409))
    await expect(dp.create('modulzuordnungen', { data: {} })).rejects.toMatchObject({
      message: 'In Semester 3 sind höchstens 6 Module erlaubt.',
      status: 409,
    })
  })

  it('studienverlaufsplan liest die abgeleitete Ansicht eines Handbuchs', async () => {
    const plan = { handbuchId: 3, semester: [{ studiensemester: 1, creditsSumme: 0, creditsAnrechenbar: 0, module: [] }] }
    const { fetchFn, dp } = setup(antwort(plan))
    expect(await dp.studienverlaufsplan(3)).toEqual(plan)
    expect(aufgerufeneUrl(fetchFn)).toBe('/api/modulhandbuecher/3/studienverlaufsplan')
  })

  it('kopiereHandbuch und veroeffentlicheHandbuch rufen die Aktionsendpunkte per POST auf', async () => {
    const kopie = setup(antwort({ id: 9, version: 'FPO 2027' }, 201))
    expect(await kopie.dp.kopiereHandbuch(3, 'FPO 2027')).toEqual({ id: 9, version: 'FPO 2027' })
    expect(aufgerufeneUrl(kopie.fetchFn)).toBe('/api/modulhandbuecher/3/kopie')
    expect(aufgerufeneMethode(kopie.fetchFn)).toBe('POST')
    expect((kopie.fetchFn.mock.calls[0][1] as RequestInit).body).toBe('{"version":"FPO 2027"}')

    const v = setup(antwort({ status: 409, meldung: 'Das Modulhandbuch ist bereits veröffentlicht.' }, 409))
    await expect(v.dp.veroeffentlicheHandbuch(3)).rejects.toMatchObject({
      status: 409,
      message: 'Das Modulhandbuch ist bereits veröffentlicht.',
    })
    expect(aufgerufeneUrl(v.fetchFn)).toBe('/api/modulhandbuecher/3/veroeffentlichung')
  })
})
