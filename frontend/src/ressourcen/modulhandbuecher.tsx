import {
  AutocompleteInput,
  Button,
  TopToolbar,
  useRecordContext,
  Create,
  DataTable,
  DateField,
  DateInput,
  Edit,
  List,
  NumberInput,
  ReferenceField,
  ReferenceInput,
  SelectField,
  SelectInput,
  SimpleForm,
  TextInput,
  minValue,
  required,
} from 'react-admin'
import ViewModuleIcon from '@mui/icons-material/ViewModule'
import { Link } from 'react-router'
import { handbuchStatus } from './darstellung'
import { ExportButton, KopierenButton, VeroeffentlichenButton } from './handbuchAktionen'

/** Öffnet den Studienplaner des Handbuchs (FA-10). */
const PlanerButton = () => {
  const record = useRecordContext()
  if (!record) return null
  return (
    <Button
      component={Link}
      to={`/modulhandbuecher/${record.id}/planer`}
      label="Studienplaner"
      onClick={(e) => e.stopPropagation()}
    >
      <ViewModuleIcon />
    </Button>
  )
}

const filter = [
  <ReferenceInput key="studiengangId" source="studiengangId" reference="studiengaenge" alwaysOn>
    <AutocompleteInput label="Studiengang" />
  </ReferenceInput>,
  <SelectInput key="status" source="status" label="Status" choices={handbuchStatus} alwaysOn />,
]

export const ModulhandbuchList = () => (
  <List filters={filter} sort={{ field: 'version', order: 'ASC' }} title="Modulhandbücher">
    <DataTable rowClick="edit">
      <DataTable.Col source="studiengangId" label="Studiengang" disableSort>
        <ReferenceField source="studiengangId" reference="studiengaenge" link={false} />
      </DataTable.Col>
      <DataTable.Col source="version" label="Version" />
      <DataTable.Col source="pruefungsordnung" label="Prüfungsordnung" />
      <DataTable.Col source="gueltigAb" label="Gültig ab" field={DateField} />
      <DataTable.Col source="status" label="Status">
        <SelectField source="status" choices={handbuchStatus} />
      </DataTable.Col>
      <DataTable.Col label="">
        <PlanerButton />
        <ExportButton />
      </DataTable.Col>
    </DataTable>
  </List>
)

const ModulhandbuchForm = () => (
  <SimpleForm>
    <ReferenceInput source="studiengangId" reference="studiengaenge">
      <AutocompleteInput label="Studiengang" validate={required()} />
    </ReferenceInput>
    <TextInput source="version" label="Version" helperText="z. B. FPO 2026, je Studiengang eindeutig" validate={required()} />
    <TextInput source="pruefungsordnung" label="Prüfungsordnung" fullWidth />
    <DateInput source="gueltigAb" label="Gültig ab" />
    <NumberInput source="anzahlSemester" label="Anzahl der Semester" validate={[required(), minValue(1)]} />
    <NumberInput source="maxModuleProSemester" label="Höchstens Module je Semester" validate={minValue(1)} />
  </SimpleForm>
)

export const ModulhandbuchCreate = () => (
  <Create title="Modulhandbuch anlegen" redirect="edit">
    <ModulhandbuchForm />
  </Create>
)

export const ModulhandbuchEdit = () => (
  <Edit
    title="Modulhandbuch bearbeiten"
    mutationMode="pessimistic"
    actions={
      <TopToolbar>
        <PlanerButton />
        <KopierenButton />
        <VeroeffentlichenButton />
        <ExportButton />
      </TopToolbar>
    }
  >
    <ModulhandbuchForm />
  </Edit>
)
