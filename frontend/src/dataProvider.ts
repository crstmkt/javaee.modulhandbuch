import { HttpError } from 'react-admin'
import type { DataProvider, Identifier, RaRecord } from 'react-admin'

/**
 * Data-Provider für das API unter /api (Konventionen siehe docs/openapi.yaml):
 * - Listen: page (ab 0), size, sort=feld,asc|desc, Filter als Query-Parameter, q für Freitext
 * - Gesamtzahl im Header X-Total-Count
 * - getMany über ids=1,2,3
 * - DELETE liefert das gelöschte Objekt
 * - Fehler im Schema { status, meldung, felder }
 */

type Fetch = typeof fetch

interface Fehler {
  status: number
  meldung: string
  felder?: Record<string, string>
}

const MAX_SIZE = 200

export function queryString(params: Record<string, unknown>): string {
  const query = new URLSearchParams()
  for (const [key, value] of Object.entries(params)) {
    if (value === undefined || value === null || value === '') continue
    query.set(key, Array.isArray(value) ? value.join(',') : String(value))
  }
  const s = query.toString()
  return s ? `?${s}` : ''
}

/** Eintrag des Studienverlaufsplans (Schema Studienverlaufsplan). */
export interface PlanEintrag {
  zuordnungId: number
  modulId: number
  titel: string
  credits: number
  art: 'PFLICHT' | 'WAHLPFLICHT'
  studienrichtung: string | null
  notengewicht: number
}

export interface Studienverlaufsplan {
  handbuchId: number
  /** creditsAnrechenbar: Pflichtmodule plus größtes Wahlpflichtmodul (FA-10). */
  semester: { studiensemester: number; creditsSumme: number; creditsAnrechenbar: number; module: PlanEintrag[] }[]
}

/** Data-Provider mit der zusätzlichen Leseoperation für den Studienplaner. */
export type ModulhandbuchDataProvider = DataProvider & {
  studienverlaufsplan(handbuchId: Identifier): Promise<Studienverlaufsplan>
  /** POST /modulhandbuecher/{id}/kopie, liefert die Kopie. */
  kopiereHandbuch(handbuchId: Identifier, version: string): Promise<RaRecord>
  /** POST /modulhandbuecher/{id}/veroeffentlichung */
  veroeffentlicheHandbuch(handbuchId: Identifier): Promise<RaRecord>
}

export function createDataProvider(
  apiUrl = '/api',
  fetchFn: Fetch = (...args) => fetch(...args),
): ModulhandbuchDataProvider {
  async function request(url: string, init: RequestInit = {}) {
    const headers = new Headers(init.headers)
    headers.set('Accept', 'application/json')
    if (init.body) headers.set('Content-Type', 'application/json')
    const response = await fetchFn(url, { ...init, headers })
    const text = await response.text()
    let body: unknown = undefined
    if (text) {
      try {
        body = JSON.parse(text)
      } catch {
        body = text
      }
    }
    if (!response.ok) {
      const fehler = body as Partial<Fehler> | undefined
      const meldung = fehler?.meldung ?? response.statusText ?? `Fehler ${response.status}`
      // react-admin zeigt body.errors an den Formularfeldern an
      throw new HttpError(meldung, response.status, { ...(fehler ?? {}), errors: fehler?.felder })
    }
    return { body, headers: response.headers }
  }

  function total(headers: Headers, fallback: number): number {
    const value = headers.get('X-Total-Count')
    return value === null ? fallback : parseInt(value, 10)
  }

  async function list(resource: string, params: Record<string, unknown>) {
    const { body, headers } = await request(`${apiUrl}/${resource}${queryString(params)}`)
    const data = (body ?? []) as RaRecord[]
    return { data, total: total(headers, data.length) }
  }

  function listParams(
    pagination: { page: number; perPage: number } | undefined,
    sort: { field: string; order: string } | undefined,
    filter: Record<string, unknown> | undefined,
  ) {
    return {
      ...(filter ?? {}),
      page: pagination ? pagination.page - 1 : undefined,
      size: pagination ? Math.min(pagination.perPage, MAX_SIZE) : undefined,
      sort: sort?.field ? `${sort.field},${sort.order.toLowerCase()}` : undefined,
    }
  }

  const url = (resource: string, id?: Identifier) =>
    id === undefined ? `${apiUrl}/${resource}` : `${apiUrl}/${resource}/${encodeURIComponent(String(id))}`

  return {
    getList: (resource, params) =>
      list(resource, listParams(params.pagination, params.sort, params.filter)) as never,

    getOne: async (resource, params) => {
      const { body } = await request(url(resource, params.id))
      return { data: body as never }
    },

    getMany: async (resource, params) => {
      if (params.ids.length === 0) return { data: [] }
      const { data } = await list(resource, { ids: params.ids, size: Math.min(params.ids.length, MAX_SIZE) })
      return { data: data as never[] }
    },

    getManyReference: (resource, params) =>
      list(resource, {
        ...listParams(params.pagination, params.sort, params.filter),
        [params.target]: params.id,
      }) as never,

    create: async (resource, params) => {
      const { body } = await request(url(resource), { method: 'POST', body: JSON.stringify(params.data) })
      return { data: body as never }
    },

    update: async (resource, params) => {
      const { body } = await request(url(resource, params.id), {
        method: 'PUT',
        body: JSON.stringify(params.data),
      })
      return { data: body as never }
    },

    updateMany: async (resource, params) => {
      for (const id of params.ids) {
        await request(url(resource, id), { method: 'PUT', body: JSON.stringify(params.data) })
      }
      return { data: params.ids }
    },

    delete: async (resource, params) => {
      const { body } = await request(url(resource, params.id), { method: 'DELETE' })
      return { data: body as never }
    },

    deleteMany: async (resource, params) => {
      for (const id of params.ids) {
        await request(url(resource, id), { method: 'DELETE' })
      }
      return { data: params.ids }
    },

    studienverlaufsplan: async (handbuchId) => {
      const { body } = await request(`${url('modulhandbuecher', handbuchId)}/studienverlaufsplan`)
      return body as Studienverlaufsplan
    },

    kopiereHandbuch: async (handbuchId, version) => {
      const { body } = await request(`${url('modulhandbuecher', handbuchId)}/kopie`, {
        method: 'POST',
        body: JSON.stringify({ version }),
      })
      return body as RaRecord
    },

    veroeffentlicheHandbuch: async (handbuchId) => {
      const { body } = await request(`${url('modulhandbuecher', handbuchId)}/veroeffentlichung`, { method: 'POST' })
      return body as RaRecord
    },
  }
}

export const dataProvider = createDataProvider()
