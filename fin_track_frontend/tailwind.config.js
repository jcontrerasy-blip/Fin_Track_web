/** @type {import('tailwindcss').Config} */
export default {
  content: ["./index.html", "./src/**/*.{js,ts,jsx,tsx}"],
  theme: {
    extend: {
      colors: {
        primary: {
          DEFAULT: "#01696f",
          hover: "#0c4e54",
          active: "#0f3638",
          highlight: "#cedcd8",
        },
        success: {
          DEFAULT: "#437a22",
          highlight: "#d4dfcc",
        },
        error: {
          DEFAULT: "#a12c7b",
          highlight: "#e0ced7",
        },
        warning: {
          DEFAULT: "#964219",
          highlight: "#ddcfc6",
        },
      },
      fontFamily: {
        sans: ["Satoshi", "Inter", "system-ui", "sans-serif"],
      },
    },
  },
  plugins: [],
};