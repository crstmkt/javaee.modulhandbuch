import { Create, DataTable, Edit, List, NumberInput, SearchInput, SimpleForm, TextInput, required } from 'react-admin'

const filter = [<SearchInput key="q" source="q" alwaysOn placeholder="Suche" />]


export const LiteraturList = () => (
  <List filters={filter} sort={{ field: 'autoren', order: 'ASC' }} title="Literatur">
    <DataTable rowClick="edit">
      <DataTable.Col source="autoren" label="Autoren" />
      <DataTable.Col source="titel" label="Titel" />
      <DataTable.Col source="jahr" label="Jahr" />
      <DataTable.Col source="auflage" label="Auflage" />
      <DataTable.Col source="verlag" label="Verlag" />
    </DataTable>
  </List>
)

const LiteraturForm = () => (
  <SimpleForm>
    <TextInput source="autoren" label="Autoren" validate={required()} fullWidth />
    <TextInput source="titel" label="Titel" validate={required()} fullWidth />
    <NumberInput source="jahr" label="Jahr" />
    <TextInput source="auflage" label="Auflage" />
    <TextInput source="verlag" label="Verlag" />
  </SimpleForm>
)

export const LiteraturCreate = () => (
  <Create title="Literatur anlegen" redirect="list">
    <LiteraturForm />
  </Create>
)

export const LiteraturEdit = () => (
  <Edit title="Literatur bearbeiten" mutationMode="pessimistic">
    <LiteraturForm />
  </Edit>
)
