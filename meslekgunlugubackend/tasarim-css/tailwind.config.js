function renk(degisken) {
  return 'rgb(var(' + degisken + ') / <alpha-value>)';
}

module.exports = {
  darkMode: 'class',
  content: [
    '../src/main/resources/templates/**/*.html',
    '../src/main/resources/static/js/uygulama.js',
    '../src/main/java/com/ornek/meslekgunlugu/kontrol/web/*.java',
  ],
  theme: {
    extend: {
      colors: {
        primary: '#616A57',
        'on-primary': '#FFFFFF',
        'primary-container': '#E4E9DF',
        'on-primary-container': '#1E2419',
        secondary: '#C06C4C',
        'on-secondary': '#FFFFFF',
        'light-surface': renk('--zemin'),
        'light-surface-container-low': renk('--zemin-dusuk'),
        'light-surface-container': renk('--zemin-kap'),
        'light-on-surface': renk('--metin'),
        'light-on-surface-variant': renk('--metin-soluk'),
        'light-outline': renk('--cizgi'),
        'light-outline-variant': renk('--cizgi-acik'),
        'dark-surface': '#141513',
        'dark-surface-container-low': '#1C1E1B',
        'dark-surface-container': '#242723',
        'dark-on-surface': '#F2F0EB',
        'dark-on-surface-variant': '#A3A69E',
        'dark-outline': '#3D403A',
        'dark-outline-variant': '#2A2D28',
        error: '#BA1A1A',
        'on-error': '#FFFFFF',
      },
      fontFamily: {
        headline: ['"Plus Jakarta Sans"', 'sans-serif'],
        body: ['Inter', 'sans-serif'],
      },
      fontSize: {
        'headline-lg-mobile': ['22px', { lineHeight: '28px', fontWeight: '700' }],
        'headline-md-mobile': ['18px', { lineHeight: '24px', fontWeight: '600' }],
        'title-md': ['16px', { lineHeight: '22px', fontWeight: '600' }],
        'body-md': ['15px', { lineHeight: '22px', fontWeight: '400' }],
        'body-sm': ['13px', { lineHeight: '18px', fontWeight: '400' }],
        'label-lg': ['14px', { lineHeight: '20px', fontWeight: '600' }],
        'label-sm': ['11px', { lineHeight: '16px', fontWeight: '500' }],
      },
    },
  },
  plugins: [require('@tailwindcss/forms'), require('@tailwindcss/container-queries')],
};
