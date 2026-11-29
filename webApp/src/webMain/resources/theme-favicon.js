(() => {
  const fileName = (value) => String(value || '').toUpperCase() === 'SAKURA' ? 'sakura'
    : String(value || '').toUpperCase() === 'LIGHT' ? 'light'
    : String(value || '').toUpperCase() === 'DARK' ? 'dark'
    : 'green';
  let variant = 'green';
  try {
    const settingsKey = Object.keys(localStorage).find((key) => key.endsWith('settings'));
    const settings = settingsKey ? JSON.parse(localStorage.getItem(settingsKey) || '{}') : {};
    const choice = settings.launcher_icon_choice || 'AUTO';
    const theme = settings.theme_mode || 'SAKURA';
    variant = choice === 'AUTO'
      ? fileName(theme === 'SYSTEM' && matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : theme)
      : fileName(choice);
  } catch (_) {}
  let icon = document.querySelector('link[rel~="icon"]');
  if (!icon) {
    icon = document.createElement('link');
    icon.rel = 'icon';
    icon.type = 'image/png';
    document.head.appendChild(icon);
  }
  icon.href = `/app-icon-${variant}.png`;
  document.querySelectorAll(".theme-app-icon").forEach((image) => { image.src = `/app-icon-${variant}.png`; });
  const manifest = document.querySelector('link[rel="manifest"]');
  if (manifest) manifest.href = `/site-${variant}.webmanifest`;
})();
