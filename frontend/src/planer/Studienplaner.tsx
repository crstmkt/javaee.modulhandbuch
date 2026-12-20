import { DndContext, PointerSensor, useDraggable, useDroppable, useSensor, useSensors } from '@dnd-kit/core'
import type { DragEndEvent } from '@dnd-kit/core'
import DragIndicatorIcon from '@mui/icons-material/DragIndicator'
import {
  Alert,
  Box,
  Button,
  Card,
  CardContent,
  Chip,
  MenuItem,
  Paper,
  Select,
  Snackbar,
  Stack,
  TextField,
  Typography,
} from '@mui/material'
import { useState } from 'react'
import type { ReactNode } from 'react'
import { Title, useDataProvider } from 'react-admin'
import { useParams } from 'react-router'
import type { ModulhandbuchDataProvider, PlanEintrag } from '../dataProvider'
import { LISTE, karteDragId, modulDragId, semesterDropId } from './logik'
import type { Art, FreiesModul } from './logik'
import { useStudienplaner } from './useStudienplaner'

const verschoben = (t: { x: number; y: number } | null) => (t ? `translate3d(${t.x}px, ${t.y}px, 0)` : undefined)

function Karte({ karte, onAendern }: { karte: PlanEintrag; onAendern: (art: Art, richtung: string | null) => void }) {
  const id = karteDragId(karte.zuordnungId)
  const drag = useDraggable({ id })
  const drop = useDroppable({ id })
  const speichereRichtung = (wert: string) => {
    const neu = wert.trim() || null
    if (neu !== karte.studienrichtung) onAendern(karte.art, neu)
  }
  return (
    <Card
      ref={(el: HTMLElement | null) => {
        drag.setNodeRef(el)
        drop.setNodeRef(el)
      }}
      variant="outlined"
      sx={{
        width: 210,
        transform: verschoben(drag.transform),
        zIndex: drag.isDragging ? 10 : undefined,
        opacity: drag.isDragging ? 0.8 : 1,
        borderColor: drop.isOver && !drag.isDragging ? 'primary.main' : undefined,
      }}
    >
      <CardContent sx={{ p: 1, '&:last-child': { pb: 1 } }}>
        <Stack direction="row" spacing={0.5} sx={{ alignItems: 'flex-start' }}>
          <Box {...drag.listeners} {...drag.attributes} sx={{ cursor: 'grab', color: 'text.secondary' }} aria-label="Karte ziehen">
            <DragIndicatorIcon fontSize="small" />
          </Box>
          <Box sx={{ flex: 1, minWidth: 0 }}>
            <Typography variant="body2" sx={{ fontWeight: 600 }}>
              {karte.titel}
            </Typography>
            <Typography variant="caption" color="text.secondary">
              {karte.credits} CP · Gewicht {(karte.notengewicht * 100).toFixed(2)} %
            </Typography>
          </Box>
        </Stack>
        <Stack spacing={0.5} sx={{ mt: 0.5 }}>
          <Select
            size="small"
            value={karte.art}
            onChange={(e) => onAendern(e.target.value as Art, karte.studienrichtung)}
            inputProps={{ 'aria-label': 'Art' }}
          >
            <MenuItem value="PFLICHT">Pflicht</MenuItem>
            <MenuItem value="WAHLPFLICHT">Wahlpflicht</MenuItem>
          </Select>
          <TextField
            key={karte.studienrichtung ?? ''}
            size="small"
            placeholder="Studienrichtung"
            defaultValue={karte.studienrichtung ?? ''}
            onBlur={(e) => speichereRichtung(e.target.value)}
            onKeyDown={(e) => e.key === 'Enter' && speichereRichtung((e.target as HTMLInputElement).value)}
          />
        </Stack>
      </CardContent>
    </Card>
  )
}

function SemesterZeile({
  semester,
  creditsAnrechenbar,
  max,
  children,
}: {
  semester: number
  creditsAnrechenbar: number
  max: number
  children: ReactNode[]
}) {
  const { setNodeRef, isOver } = useDroppable({ id: semesterDropId(semester) })
  // Überfüllen ist erlaubt; geprüft wird erst beim Veröffentlichen (FA-10)
  const ueberfuellt = creditsAnrechenbar > max
  return (
    <Paper
      ref={setNodeRef}
      variant="outlined"
      sx={{ p: 1, mb: 1, minHeight: 90, bgcolor: isOver ? 'action.hover' : undefined }}
    >
      <Stack direction="row" spacing={1} sx={{ alignItems: 'center', mb: 1 }}>
        <Typography variant="subtitle2">Semester {semester}</Typography>
        <Chip
          size="small"
          color={ueberfuellt ? 'warning' : 'default'}
          label={`${creditsAnrechenbar}/${max} CP`}
          title="Anrechenbare Credits: Pflichtmodule plus größtes Wahlpflichtmodul"
        />
      </Stack>
      <Stack direction="row" spacing={1} useFlexGap sx={{ flexWrap: 'wrap' }}>
        {children}
      </Stack>
    </Paper>
  )
}

function ListenModul({ modul }: { modul: FreiesModul }) {
  const { setNodeRef, listeners, attributes, transform, isDragging } = useDraggable({ id: modulDragId(modul.id) })
  return (
    <Paper
      ref={setNodeRef}
      {...listeners}
      {...attributes}
      variant="outlined"
      sx={{ p: 1, mb: 0.5, cursor: 'grab', transform: verschoben(transform), zIndex: isDragging ? 10 : undefined, position: 'relative' }}
    >
      <Typography variant="body2">{modul.titel}</Typography>
      <Typography variant="caption" color="text.secondary">
        {modul.credits} CP
      </Typography>
    </Paper>
  )
}

function Liste({ freie, suche, onSuche }: { freie: FreiesModul[]; suche: string; onSuche: (q: string) => void }) {
  const { setNodeRef, isOver } = useDroppable({ id: LISTE })
  return (
    <Paper ref={setNodeRef} variant="outlined" sx={{ p: 1, width: 280, flexShrink: 0, bgcolor: isOver ? 'action.hover' : undefined }}>
      <Typography variant="subtitle2" sx={{ mb: 1 }}>
        Verfügbare Module
      </Typography>
      <TextField size="small" fullWidth placeholder="Suchen" value={suche} onChange={(e) => onSuche(e.target.value)} sx={{ mb: 1 }} />
      {freie.map((m) => (
        <ListenModul key={m.id} modul={m} />
      ))}
      {freie.length === 0 && (
        <Typography variant="caption" color="text.secondary">
          Keine freien Module
        </Typography>
      )}
    </Paper>
  )
}

function RasterEinstellungen({
  anzahlSemester,
  max,
  onUebernehmen,
}: {
  anzahlSemester: number
  max: number
  onUebernehmen: (anzahl: number, max: number) => void
}) {
  const [anzahl, setAnzahl] = useState(String(anzahlSemester))
  const [maximum, setMaximum] = useState(String(max))
  return (
    <Stack direction="row" spacing={1} sx={{ alignItems: 'center' }}>
      <TextField size="small" type="number" label="Semester" value={anzahl} onChange={(e) => setAnzahl(e.target.value)} sx={{ width: 110 }} />
      <TextField size="small" type="number" label="Max. CP je Semester" value={maximum} onChange={(e) => setMaximum(e.target.value)} sx={{ width: 190 }} />
      <Button variant="outlined" onClick={() => onUebernehmen(Number(anzahl), Number(maximum))}>
        Übernehmen
      </Button>
    </Stack>
  )
}

/** Studienplaner (FA-10): Raster der Semester in der Mitte, freie Module rechts; Menüleiste kommt aus dem Layout. */
export function Studienplaner() {
  const { id } = useParams()
  const dp = useDataProvider() as ModulhandbuchDataProvider
  const planer = useStudienplaner(Number(id), dp)
  const sensors = useSensors(useSensor(PointerSensor, { activationConstraint: { distance: 5 } }))
  const { handbuch, plan } = planer

  const onDragEnd = (e: DragEndEvent) => {
    void planer.ablegen(String(e.active.id), e.over ? String(e.over.id) : null)
  }

  return (
    <Box sx={{ p: 2 }}>
      <Title title="Studienplaner" />
      {handbuch && (
        <Stack direction="row" spacing={2} useFlexGap sx={{ alignItems: 'center', flexWrap: 'wrap', mb: 2 }}>
          <Typography variant="h6">Studienplaner {handbuch.version}</Typography>
          {handbuch.status === 'VEROEFFENTLICHT' && <Chip color="info" label="Veröffentlicht – nicht änderbar" />}
          <Box sx={{ flex: 1 }} />
          <RasterEinstellungen
            key={`${handbuch.anzahlSemester}-${handbuch.maxCreditsProSemester}`}
            anzahlSemester={handbuch.anzahlSemester}
            max={handbuch.maxCreditsProSemester}
            onUebernehmen={planer.aendereRaster}
          />
        </Stack>
      )}
      {/* Am unteren Fensterrand, damit die Meldung auch nach einem Ablegen weiter unten sichtbar ist. */}
      <Snackbar open={planer.meldung !== null} anchorOrigin={{ vertical: 'bottom', horizontal: 'center' }}>
        <Alert severity="error" variant="filled" onClose={planer.schliesseMeldung} sx={{ boxShadow: 6 }}>
          {planer.meldung}
        </Alert>
      </Snackbar>
      {plan && handbuch && (
        <DndContext sensors={sensors} onDragEnd={onDragEnd}>
          <Stack direction="row" spacing={2} sx={{ alignItems: 'flex-start' }}>
            <Box sx={{ flex: 1, minWidth: 0 }}>
              {plan.semester.map((s) => (
                <SemesterZeile key={s.studiensemester} semester={s.studiensemester} creditsAnrechenbar={s.creditsAnrechenbar} max={handbuch.maxCreditsProSemester}>
                  {s.module.map((k) => (
                    <Karte key={k.zuordnungId} karte={k} onAendern={(art, richtung) => planer.aendereKarte(k, art, richtung)} />
                  ))}
                </SemesterZeile>
              ))}
            </Box>
            <Liste freie={planer.freie} suche={planer.suche} onSuche={planer.sucheAendern} />
          </Stack>
        </DndContext>
      )}
    </Box>
  )
}
