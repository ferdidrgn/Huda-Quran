/**
 * Request the narrowest Content scope that authorizes the route. A verse
 * response may include audio, translations, or tafsir using quran.read;
 * adding their catalog scopes would reject clients approved for Quran text only.
 * Keep this separate from the route allowlist in index.js.
 */
function contentScopeForRoute(route) {
  if (/^content\/api\/v4\/(?:chapter_recitations\/|resources\/(?:recitations|chapter_reciters)$)/.test(route)) {
    return "content.audio.read";
  }
  if (route === "content/api/v4/resources/translations") return "content.translations.read";
  if (route === "content/api/v4/resources/tafsirs") return "content.tafsirs.read";
  return "content.quran.read";
}

module.exports = { contentScopeForRoute };
