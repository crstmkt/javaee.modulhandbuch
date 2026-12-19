import type { RaRecord } from 'react-admin'

/** Anzeige eines Dozenten in Auswahlfeldern, z. B. "Prof. Dr. Anna Müller". */
export const dozentName = (d: RaRecord) => [d.titel, d.vorname, d.nachname].filter(Boolean).join(' ')

/** Anzeige eines Literatureintrags in Auswahlfeldern. */
export const literaturName = (l: RaRecord) => `${l.autoren}: ${l.titel}${l.jahr ? ` (${l.jahr})` : ''}`

/** Auswahl für Modul.haeufigkeit. */
export const haeufigkeiten = [
  { id: 'WINTERSEMESTER', name: 'Wintersemester' },
  { id: 'SOMMERSEMESTER', name: 'Sommersemester' },
  { id: 'JEDES_SEMESTER', name: 'Jedes Semester' },
]

/** Auswahl für Modulhandbuch.status. */
export const handbuchStatus = [
  { id: 'ENTWURF', name: 'Entwurf' },
  { id: 'VEROEFFENTLICHT', name: 'Veröffentlicht' },
]
