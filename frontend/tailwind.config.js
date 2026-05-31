/** @type {import('tailwindcss').Config} */

export default {
  darkMode: "class",
  content: ["./index.html", "./src/**/*.{js,ts,vue}"],
  theme: {
    container: {
      center: true,
    },
    extend: {
      colors: {
        'dark-bg': '#0A1628',
        'dark-card': '#111D33',
        'dark-border': '#1A2D4A',
        'cyan-accent': '#00E5FF',
        'cyan-glow': '#00E5FF33',
        'safe-green': '#00C853',
        'warn-yellow': '#FFD600',
        'alarm-red': '#FF1744',
      },
      animation: {
        'pulse-alarm': 'pulse-alarm 1s ease-in-out infinite',
        'slide-up': 'slide-up 0.3s ease-out',
        'fade-in': 'fade-in 0.3s ease-out',
      },
      keyframes: {
        'pulse-alarm': {
          '0%, 100%': { boxShadow: '0 0 8px #FF174466, inset 0 0 8px #FF174433' },
          '50%': { boxShadow: '0 0 24px #FF1744CC, inset 0 0 16px #FF174466' },
        },
        'slide-up': {
          '0%': { transform: 'translateY(40px)', opacity: '0' },
          '100%': { transform: 'translateY(0)', opacity: '1' },
        },
        'fade-in': {
          '0%': { opacity: '0' },
          '100%': { opacity: '1' },
        },
      },
      fontFamily: {
        mono: ['"SF Mono"', '"Fira Code"', '"Cascadia Code"', 'monospace'],
      },
    },
  },
  plugins: [],
};
