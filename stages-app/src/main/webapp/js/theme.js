(function () {
  var storageKey = "stages-theme";
  var theme = "light";

  try {
    theme = localStorage.getItem(storageKey) || (window.matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light");
  } catch (error) {
    console.warn("Theme preference could not be loaded.", error);
  }

  function updateButtons() {
    document.querySelectorAll(".theme-toggle").forEach(function (button) {
      button.setAttribute("aria-pressed", String(theme === "dark"));
      button.setAttribute("aria-label", theme === "dark" ? "Switch to light theme" : "Switch to dark theme");
      button.setAttribute("title", theme === "dark" ? "Switch to light theme" : "Switch to dark theme");
    });
  }

  function applyTheme(nextTheme) {
    theme = nextTheme === "dark" ? "dark" : "light";
    document.documentElement.setAttribute("data-theme", theme);
    updateButtons();
  }

  applyTheme(theme);
  document.addEventListener("click", function (event) {
    var button = event.target && event.target.closest
      ? event.target.closest(".theme-toggle")
      : null;
    if (!button) {
      return;
    }

    var nextTheme = theme === "dark" ? "light" : "dark";
    applyTheme(nextTheme);
    try {
      localStorage.setItem(storageKey, nextTheme);
    } catch (error) {
      console.warn("Theme preference could not be saved.", error);
    }
  });

  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", updateButtons);
  } else {
    updateButtons();
  }
})();
