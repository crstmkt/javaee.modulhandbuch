// @vitest-environment jsdom
import { cleanup, fireEvent, render, screen, waitForElementToBeRemoved, within } from '@testing-library/react'
import { AdminContext, HttpError } from 'react-admin'
import { MemoryRouter, Route, Routes } from 'react-router'
import { afterEach, describe, expect, it } from 'vitest'
import { Studienplaner } from './Studienplaner'
import { mockDp } from './testdaten'

const zeige = (dp: ReturnType<typeof mockDp>) =>
  render(
    <MemoryRouter initialEntries={['/modulhandbuecher/1/planer']}>
      <AdminContext dataProvider={dp}>
        <Routes>
          <Route path="/modulhandbuecher/:id/planer" element={<Studienplaner />} />
        </Routes>
      </AdminContext>
    </MemoryRouter>,
  )

describe('Studienplaner', () => {
  afterEach(cleanup)

  it('zeigt je Semester eine Zeile mit den Karten in Positionsreihenfolge und rechts die freien Module', async () => {
    zeige(mockDp())

    expect(await screen.findByText('Semester 3')).toBeTruthy()
    const s1 = screen.getByText('Semester 1').closest('.MuiPaper-root') as HTMLElement
    const karten = within(s1).getAllByText(/Mathematik 1|Programmierung 1/).map((e) => e.textContent)
    expect(karten).toEqual(['Mathematik 1', 'Programmierung 1'])
    expect(within(s1).getByText('10 CP')).toBeTruthy()
    expect(within(s1).getByText('2/2 Module')).toBeTruthy()
    expect(screen.getByText('Semester 2')).toBeTruthy()

    const liste = screen.getByText('Verfügbare Module').closest('.MuiPaper-root') as HTMLElement
    expect(await within(liste).findByText('Künstliche Intelligenz')).toBeTruthy()
    expect(within(liste).queryByText('Mathematik 1')).toBeNull()
  })

  it('zeigt eine Ablehnung als Meldung am unteren Fensterrand, die sich schließen lässt', async () => {
    const dp = mockDp()
    dp.update.mockRejectedValueOnce(new HttpError('Das Maximum kann nicht auf 1 gesenkt werden.', 409, {}))
    zeige(dp)

    fireEvent.change(await screen.findByLabelText('Max. Module je Semester'), { target: { value: '1' } })
    fireEvent.click(screen.getByRole('button', { name: 'Übernehmen' }))

    const meldung = await screen.findByRole('alert')
    expect(meldung.textContent).toContain('kann nicht auf 1 gesenkt')
    expect(meldung.closest('.MuiSnackbar-root')).not.toBeNull()

    fireEvent.click(within(meldung).getByRole('button', { name: /close/i }))
    await waitForElementToBeRemoved(() => screen.queryByRole('alert'))
  })
})
