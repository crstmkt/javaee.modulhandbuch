import {
  ArrayInput,
  AutocompleteArrayInput,
  AutocompleteInput,
  Create,
  DataTable,
  Edit,
  List,
  NumberField,
  NumberInput,
  ReferenceArrayInput,
  ReferenceInput,
  SearchInput,
  SelectInput,
  SimpleFormIterator,
  TabbedForm,
  TextInput,
  minValue,
  required,
  useRecordContext,
} from 'react-admin'
import { haeufigkeiten } from './darstellung'

const filter = [<SearchInput key="q" source="q" alwaysOn placeholder="Suche" />]

export const ModulList = () => (
  <List filters={filter} sort={{ field: 'titel', order: 'ASC' }} title="Module">
    <DataTable rowClick="edit">
      <DataTable.Col source="kennnummer" label="Kennnummer" />
      <DataTable.Col source="titel" label="Titel" />
      <DataTable.Col source="credits" label="Credits" field={NumberField} />
      <DataTable.Col source="workload" label="Workload (h)" field={NumberField} />
      <DataTable.Col source="kontaktzeit" label="Kontaktzeit (h)" field={NumberField} />
      <DataTable.Col source="selbststudium" label="Selbststudium (h)" field={NumberField} disableSort />
    </DataTable>
  </List>
)

/** Selbststudium wird im Backend berechnet (workload - kontaktzeit) und nur angezeigt. */
const Selbststudium = () => {
  const record = useRecordContext()
  if (record?.selbststudium === undefined) return null
  return <p>Selbststudium: {record.selbststudium} h (berechnet)</p>
}

const text = (source: string, label: string) => (
  <TextInput source={source} label={label} multiline minRows={2} fullWidth />
)

const ModulForm = () => (
  <TabbedForm>
    <TabbedForm.Tab label="Kopfdaten">
      <TextInput source="kennnummer" label="Kennnummer" helperText="Optional, bei Angabe eindeutig" />
      <TextInput source="titel" label="Titel" validate={required()} fullWidth />
      <NumberInput source="credits" label="Credits" validate={[required(), minValue(0)]} />
      <NumberInput source="workload" label="Workload (Stunden)" validate={[required(), minValue(0)]} />
      <NumberInput source="kontaktzeit" label="Kontaktzeit (Stunden)" validate={[required(), minValue(0)]} />
      <Selbststudium />
      <NumberInput source="dauerSemester" label="Dauer (Semester)" defaultValue={1} validate={[required(), minValue(1)]} />
      <SelectInput source="haeufigkeit" label="Häufigkeit" choices={haeufigkeiten} validate={required()} />
    </TabbedForm.Tab>
    <TabbedForm.Tab label="Lehrveranstaltungen">
      <ArrayInput source="lehrveranstaltungen" label="Lehrveranstaltungen">
        <SimpleFormIterator inline>
          <TextInput source="art" label="Art" helperText="z. B. Vorlesung, Übung, Praktikum" validate={required()} />
          <NumberInput source="sws" label="SWS" validate={[required(), minValue(0)]} />
          <NumberInput source="gruppengroesse" label="Gruppengröße" />
        </SimpleFormIterator>
      </ArrayInput>
    </TabbedForm.Tab>
    <TabbedForm.Tab label="Inhalte">
      {text('lernergebnisse', 'Lernergebnisse')}
      {text('inhalte', 'Inhalte')}
      {text('lehrUndLernformen', 'Lehr- und Lernformen')}
      {text('formaleVoraussetzungen', 'Teilnahmevoraussetzungen (formal)')}
      {text('inhaltlicheVoraussetzungen', 'Teilnahmevoraussetzungen (inhaltlich)')}
      {text('pruefungsform', 'Prüfungsform')}
      {text('pruefungsvorleistung', 'Prüfungsvorleistung')}
      {text('vergabeVoraussetzungen', 'Voraussetzungen für die Vergabe von Kreditpunkten')}
      {text('verwendung', 'Verwendung des Moduls')}
      {text('sonstiges', 'Sonstiges')}
    </TabbedForm.Tab>
    <TabbedForm.Tab label="Personen und Literatur">
      <ReferenceInput source="modulbeauftragterId" reference="dozenten">
        <AutocompleteInput label="Modulbeauftragter" fullWidth />
      </ReferenceInput>
      <ReferenceArrayInput source="lehrendeIds" reference="dozenten">
        <AutocompleteArrayInput label="Lehrende" fullWidth />
      </ReferenceArrayInput>
      <ReferenceArrayInput source="literaturIds" reference="literatur">
        <AutocompleteArrayInput label="Literatur" fullWidth />
      </ReferenceArrayInput>
    </TabbedForm.Tab>
  </TabbedForm>
)

export const ModulCreate = () => (
  <Create title="Modul anlegen" redirect="edit">
    <ModulForm />
  </Create>
)

export const ModulEdit = () => (
  <Edit title="Modul bearbeiten" mutationMode="pessimistic">
    <ModulForm />
  </Edit>
)
