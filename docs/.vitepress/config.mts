import { defineConfig } from "vitepress";

// https://vitepress.dev/reference/site-config
export default defineConfig({
  title: "ISI Dokumentation",
  description: "Informationssystem für soziale Infrastrukturplanung",
  head: [
    [
      "link",
      {
        rel: "icon",
        href: `https://assets.muenchen.de/logos/lhm/icon-lhm-muenchen-32.png`,
      },
    ],
  ],
  lastUpdated: true,
  themeConfig: {
    // https://vitepress.dev/reference/default-theme-config
    nav: [
      { text: "Home", link: "/" },
      { text: "Release Notes", link: "/release_notes" },
      { text: "Einführung", link: "/einfuehrung" },
      { text: "Technischer Setup", link: "/technical_setup" },
      { text: "Externe Dienste", link: "/externe-dienste" },
      { text: "Build und Deployment", link: "/images-mit-github-actions" },
      { text: "Roadmap", link: "/roadmap" },
      { text: "Konventionen", link: "/conventions" },
      { text: "Kontakt", link: "/contact" },
      {
        text: "Impressum",
        link: "https://opensource.muenchen.de/impress.html",
      },
    ],

    socialLinks: [{ icon: "github", link: "https://github.com/it-at-m/isi" }],

    footer: {
      message: `<a href="https://opensource.muenchen.de/impress.html">Impressum und Kontakt</a>`,
    },

    search: {
      provider: "local",
    },
  },
});
