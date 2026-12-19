import {
  Create,
  DataTable,
  Edit,
  List,
  NumberField,
  NumberInput,
  SearchInput,
  SimpleForm,
  TextInput,
  minValue,
  required,
} from 'react-admin'

const filter = [<SearchInput key="q" source="q" alwaysOn placeholder="Suche" />]

export const StudiengangList = () => (
  <List filters={filter} sort={{ field: 'name', order: 'ASC' }} title="Studiengänge">
    <DataTable rowClick="edit">
      <DataTable.Col source="name" label="Name" />
      <DataTable.Col source="abschluss" label="Abschluss" />
      <DataTable.Col source="gesamtCredits" label="Gesamt-Credits" field={NumberField} />
    </DataTable>
  </List>
)

const StudiengangForm = () => (
  <SimpleForm>
    <TextInput source="name" label="Name" validate={required()} fullWidth />
    <TextInput source="abschluss" label="Abschluss" validate={required()} fullWidth />
    <NumberInput source="gesamtCredits" label="Gesamt-Credits" validate={[required(), minValue(1)]} />
  </SimpleForm>
)

export const StudiengangCreate = () => (
  <Create title="Studiengang anlegen" redirect="list">
    <StudiengangForm />
  </Create>
)

export const StudiengangEdit = () => (
  <Edit title="Studiengang bearbeiten" mutationMode="pessimistic">
    <StudiengangForm />
  </Edit>
)
