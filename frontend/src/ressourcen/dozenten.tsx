import { Create, DataTable, Edit, List, SearchInput, SimpleForm, TextInput, required } from 'react-admin'

const filter = [<SearchInput key="q" source="q" alwaysOn placeholder="Suche" />]


export const DozentList = () => (
  <List filters={filter} sort={{ field: 'nachname', order: 'ASC' }} title="Dozenten">
    <DataTable rowClick="edit">
      <DataTable.Col source="titel" label="Titel" />
      <DataTable.Col source="vorname" label="Vorname" />
      <DataTable.Col source="nachname" label="Nachname" />
    </DataTable>
  </List>
)

const DozentForm = () => (
  <SimpleForm>
    <TextInput source="titel" label="Titel" />
    <TextInput source="vorname" label="Vorname" />
    <TextInput source="nachname" label="Nachname" validate={required()} />
  </SimpleForm>
)

export const DozentCreate = () => (
  <Create title="Dozent anlegen" redirect="list">
    <DozentForm />
  </Create>
)

export const DozentEdit = () => (
  <Edit title="Dozent bearbeiten" mutationMode="pessimistic">
    <DozentForm />
  </Edit>
)
