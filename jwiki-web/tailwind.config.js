/** @type {import('tailwindcss').Config} */
export default {
  darkMode: 'class',
  content: [
    "./index.html",
    "./src/**/*.{vue,js,ts,jsx,tsx}",
  ],
  theme: {
    extend: {
      fontFamily: {
        sans: ['Geist', 'SF Pro Display', 'Helvetica Neue', 'sans-serif'],
        mono: ['Geist Mono', 'SF Mono', 'JetBrains Mono', 'monospace'],
        serif: ['Newsreader', 'Georgia', 'serif'],
      },
      colors: {
        canvas: '#FBFBFA',
        border: '#EAEAEA',
        muted: '#787774',
        'text-primary': '#111111',
      },
    },
  },
  plugins: [],
}
