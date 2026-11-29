import { expect, test } from '@playwright/test';

test.beforeEach(async ({ page }) => {
  await page.goto('/login');
  await page.getByLabel('Correo electrónico').fill(process.env['E2E_EMAIL']!);
  await page.getByLabel('Contraseña', { exact: true }).fill(process.env['E2E_PASSWORD']!);
  await page.getByRole('button', { name: 'Ingresar', exact: true }).click();
  await expect(page.getByRole('heading', { name: 'Próximas citas' })).toBeVisible();
});

test('un propietario preseleccionado debe existir en el catálogo', async ({ page }) => {
  await page.goto('/mascotas/nuevo?propietarioId=999999999');
  await page.getByLabel('Nombre', { exact: true }).fill('Paciente');
  await page.getByLabel('Especie').fill('Gato');
  const guardar = page.getByRole('button', { name: 'Guardar', exact: true });
  await expect(guardar).toBeDisabled();
  await page.getByLabel('Propietario', { exact: true }).selectOption({ index: 1 });
  await expect(guardar).toBeEnabled();
});

test('la interfaz recupera el listado después de errores y pide login ante un 401', async ({ page }) => {
  const ruta = '**/api/mascotas';
  for (const [estado, aviso] of [
    [0, 'No se pudo conectar con la API.'],
    [403, 'No tienes permiso para esta operación.'],
    [500, 'Ocurrió un error en el servidor. Intenta de nuevo.'],
  ] as const) {
    await page.route(ruta, r => estado === 0 ? r.abort('failed') : r.fulfill({
      status: estado, json: estado === 500 ? { mensaje: 'detalle interno' } : {},
    }));
    await page.goto('/mascotas');
    await expect(page.getByRole('alert')).toHaveText(aviso);
    await page.unroute(ruta);
    await page.reload();
    await expect(page.getByRole('table')).toBeVisible();
  }
  await page.route(ruta, r => r.fulfill({ status: 401, json: {} }));
  await page.goto('/mascotas');
  await expect(page).toHaveURL(/\/login$/);
  expect(await page.evaluate(() => sessionStorage.getItem('huellitas.sesion'))).toBeNull();
});
