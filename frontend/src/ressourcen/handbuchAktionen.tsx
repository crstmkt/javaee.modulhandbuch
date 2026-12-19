import ContentCopyIcon from '@mui/icons-material/ContentCopy'
import DownloadIcon from '@mui/icons-material/Download'
import PublishIcon from '@mui/icons-material/Publish'
import { Dialog, DialogActions, DialogContent, DialogTitle, TextField } from '@mui/material'
import { useState } from 'react'
import { Button, useDataProvider, useNotify, useRecordContext, useRedirect, useRefresh } from 'react-admin'
import type { ModulhandbuchDataProvider } from '../dataProvider'

const meldung = (e: unknown) => (e instanceof Error && e.message ? e.message : 'Aktion fehlgeschlagen.')

/** Kopiert das Handbuch unter einer neuen Version und öffnet die Kopie (FA-02). */
export const KopierenButton = () => {
  const record = useRecordContext()
  const dp = useDataProvider() as ModulhandbuchDataProvider
  const notify = useNotify()
  const redirect = useRedirect()
  const [offen, setOffen] = useState(false)
  const [version, setVersion] = useState('')
  const [laeuft, setLaeuft] = useState(false)
  if (!record) return null

  const kopieren = async () => {
    setLaeuft(true)
    try {
      const kopie = await dp.kopiereHandbuch(record.id, version)
      setOffen(false)
      notify(`Kopie „${kopie.version}“ angelegt`, { type: 'success' })
      redirect('edit', 'modulhandbuecher', kopie.id)
    } catch (e) {
      notify(meldung(e), { type: 'error' })
    } finally {
      setLaeuft(false)
    }
  }

  return (
    <>
      <Button label="Kopieren" onClick={() => { setVersion(''); setOffen(true) }}>
        <ContentCopyIcon />
      </Button>
      <Dialog open={offen} onClose={() => setOffen(false)}>
        <DialogTitle>Modulhandbuch kopieren</DialogTitle>
        <DialogContent>
          <TextField
            autoFocus
            fullWidth
            margin="dense"
            label="Neue Version"
            helperText="z. B. FPO 2027, im Studiengang eindeutig"
            value={version}
            onChange={(e) => setVersion(e.target.value)}
          />
        </DialogContent>
        <DialogActions>
          <Button label="Abbrechen" onClick={() => setOffen(false)} />
          <Button label="Kopieren" variant="contained" disabled={!version.trim() || laeuft} onClick={kopieren} />
        </DialogActions>
      </Dialog>
    </>
  )
}

/** Veröffentlicht das Handbuch; danach ist es gesperrt (FA-02). */
export const VeroeffentlichenButton = () => {
  const record = useRecordContext()
  const dp = useDataProvider() as ModulhandbuchDataProvider
  const notify = useNotify()
  const refresh = useRefresh()
  const [laeuft, setLaeuft] = useState(false)
  if (!record) return null

  const veroeffentlichen = async () => {
    if (!window.confirm('Veröffentlichen kann nicht rückgängig gemacht werden. Fortfahren?')) return
    setLaeuft(true)
    try {
      await dp.veroeffentlicheHandbuch(record.id)
      notify('Modulhandbuch veröffentlicht', { type: 'success' })
      refresh()
    } catch (e) {
      notify(meldung(e), { type: 'error' })
    } finally {
      setLaeuft(false)
    }
  }

  return (
    <Button label="Veröffentlichen" disabled={laeuft || record.status === 'VEROEFFENTLICHT'} onClick={veroeffentlichen}>
      <PublishIcon />
    </Button>
  )
}

/** Lädt das Handbuch als Word-Datei herunter (FA-06); auch für veröffentlichte Handbücher. */
export const ExportButton = () => {
  const record = useRecordContext()
  if (!record) return null
  return (
    <Button
      component="a"
      href={`/api/modulhandbuecher/${encodeURIComponent(String(record.id))}/export?format=docx`}
      download
      label="Word-Export"
      onClick={(e) => e.stopPropagation()}
    >
      <DownloadIcon />
    </Button>
  )
}
