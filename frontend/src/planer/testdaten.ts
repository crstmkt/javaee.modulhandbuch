import { vi } from 'vitest'
import type { ModulhandbuchDataProvider, PlanEintrag, Studienverlaufsplan } from '../dataProvider'

export const karte = (zuordnungId: number, modulId: number, titel: string, credits = 5): PlanEintrag => ({
  zuordnungId,
  modulId,
  titel,
  credits,
  art: 'PFLICHT',
  studienrichtung: null,
  notengewicht: credits / 180,
})

/** Handbuch 1 mit 3 Semestern: S1 = Mathe (z10), Prog (z11); S2 = DB (z12); S3 leer. */
export const plan = (): Studienverlaufsplan => ({
  handbuchId: 1,
  semester: [
    { studiensemester: 1, creditsSumme: 10, creditsAnrechenbar: 10, module: [karte(10, 1, 'Mathematik 1'), karte(11, 2, 'Programmierung 1')] },
    { studiensemester: 2, creditsSumme: 5, creditsAnrechenbar: 5, module: [karte(12, 3, 'Datenbanken')] },
    { studiensemester: 3, creditsSumme: 0, creditsAnrechenbar: 0, module: [] },
  ],
})

export const freie = () => [
  { id: 4, titel: 'Künstliche Intelligenz', credits: 6 },
  { id: 5, titel: 'Software Engineering', credits: 5 },
]

export const handbuch = {
  id: 1,
  studiengangId: 7,
  version: 'FPO 2026',
  pruefungsordnung: 'FPO März 2026',
  gueltigAb: '2026-10-01',
  status: 'ENTWURF' as const,
  anzahlSemester: 3,
  maxCreditsProSemester: 30,
}

/** Gemockter Data-Provider mit Handbuch, Plan und freien Modulen. */
export function mockDp() {
  return {
    getList: vi.fn().mockImplementation(async () => ({ data: freie(), total: 2 })),
    getOne: vi.fn().mockResolvedValue({ data: handbuch }),
    getMany: vi.fn(),
    getManyReference: vi.fn(),
    create: vi.fn().mockResolvedValue({ data: { id: 99 } }),
    update: vi.fn().mockResolvedValue({ data: { id: 1 } }),
    updateMany: vi.fn(),
    delete: vi.fn().mockResolvedValue({ data: { id: 1 } }),
    deleteMany: vi.fn(),
    studienverlaufsplan: vi.fn().mockImplementation(async () => plan()),
    kopiereHandbuch: vi.fn(),
    veroeffentlicheHandbuch: vi.fn(),
  } satisfies ModulhandbuchDataProvider
}
