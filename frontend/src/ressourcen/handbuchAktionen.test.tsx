// @vitest-environment jsdom
import { cleanup, fireEvent, render, screen } from '@testing-library/react'
import { AdminContext, HttpError, Notification, RecordContextProvider } from 'react-admin'
import { afterEach, describe, expect, it, vi } from 'vitest'
import { handbuch, mockDp } from '../planer/testdaten'
import { VeroeffentlichenButton } from './handbuchAktionen'

describe('VeroeffentlichenButton', () => {
  afterEach(() => {
    cleanup()
    vi.restoreAllMocks()
  })

  it('zeigt die Ablehnung wegen überfüllter Semester als Fehlermeldung', async () => {
    vi.spyOn(window, 'confirm').mockReturnValue(true)
    const dp = mockDp()
    const text = 'Semester 3 hat 35 von höchstens 30 anrechenbaren CP.'
    dp.veroeffentlicheHandbuch.mockRejectedValueOnce(new HttpError(text, 409, {}))
    render(
      <AdminContext dataProvider={dp}>
        <RecordContextProvider value={handbuch}>
          <VeroeffentlichenButton />
        </RecordContextProvider>
        <Notification />
      </AdminContext>,
    )

    fireEvent.click(screen.getByRole('button', { name: 'Veröffentlichen' }))

    expect(await screen.findByText(text)).toBeTruthy()
    expect(dp.veroeffentlicheHandbuch).toHaveBeenCalledWith(1)
  })
})
