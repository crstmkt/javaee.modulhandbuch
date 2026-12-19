import { Admin, CustomRoutes, Resource } from 'react-admin'
import { Route } from 'react-router'
import { dataProvider } from './dataProvider'
import { Studienplaner } from './planer/Studienplaner'
import { dozentName, literaturName } from './ressourcen/darstellung'
import { DozentCreate, DozentEdit, DozentList } from './ressourcen/dozenten'
import { ModulhandbuchCreate, ModulhandbuchEdit, ModulhandbuchList } from './ressourcen/modulhandbuecher'
import { ModulCreate, ModulEdit, ModulList } from './ressourcen/module'
import { LiteraturCreate, LiteraturEdit, LiteraturList } from './ressourcen/literatur'
import { StudiengangCreate, StudiengangEdit, StudiengangList } from './ressourcen/studiengaenge'

function App() {
  return (
    <Admin title="Modulhandbuch-Verwaltung" dataProvider={dataProvider}>
      <Resource
        name="studiengaenge"
        options={{ label: 'Studiengänge' }}
        recordRepresentation="name"
        list={StudiengangList}
        create={StudiengangCreate}
        edit={StudiengangEdit}
      />
      <Resource
        name="modulhandbuecher"
        options={{ label: 'Modulhandbücher' }}
        recordRepresentation="version"
        list={ModulhandbuchList}
        create={ModulhandbuchCreate}
        edit={ModulhandbuchEdit}
      />
      <Resource
        name="module"
        options={{ label: 'Module' }}
        recordRepresentation="titel"
        list={ModulList}
        create={ModulCreate}
        edit={ModulEdit}
      />
      <Resource
        name="dozenten"
        options={{ label: 'Dozenten' }}
        recordRepresentation={dozentName}
        list={DozentList}
        create={DozentCreate}
        edit={DozentEdit}
      />
      <Resource
        name="literatur"
        options={{ label: 'Literatur' }}
        recordRepresentation={literaturName}
        list={LiteraturList}
        create={LiteraturCreate}
        edit={LiteraturEdit}
      />
      <CustomRoutes>
        <Route path="/modulhandbuecher/:id/planer" element={<Studienplaner />} />
      </CustomRoutes>
    </Admin>
  )
}

export default App
