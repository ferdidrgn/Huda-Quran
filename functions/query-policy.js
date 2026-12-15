/** Reject ambiguous or unbounded user input before forwarding to Quran Foundation. */
function validateQuery(url, allowlist, isSearch) {
  const result = new URLSearchParams();
  const seen = new Set();
  for (const [key, value] of url.searchParams.entries()) {
    if (!allowlist.has(key) || seen.has(key) || value.length > (key === "query" ? 200 : 500)) {
      throw invalidQuery();
    }
    seen.add(key);
    result.append(key, value);
  }

  if (isSearch && (!result.get("query")?.trim() || !["quick", "advanced"].includes(result.get("mode")))) {
    throw invalidQuery();
  }
  if (result.has("page") && !boundedInteger(result.get("page"), 1, 10_000)) throw invalidQuery();
  if (result.has("per_page") && !boundedInteger(result.get("per_page"), 1, 50)) throw invalidQuery();
  if (result.has("size") && !boundedInteger(result.get("size"), 1, 100)) throw invalidQuery();
  if (result.has("audio") && !boundedInteger(result.get("audio"), 1, 100_000)) throw invalidQuery();
  for (const key of ["translations", "tafsirs", "translation_ids"]) {
    if (result.has(key) && !/^\d+(?:,\d+)*$/.test(result.get(key))) throw invalidQuery();
  }
  if (result.has("segments") && !["true", "false"].includes(result.get("segments"))) throw invalidQuery();
  if ((result.has("words") && result.get("words") !== "true") ||
      (result.has("word_fields") && (result.get("words") !== "true" || result.get("word_fields") !== "text_uthmani"))) {
    throw invalidQuery();
  }
  return result;
}

function boundedInteger(value, min, max) {
  return /^\d+$/.test(value) && Number(value) >= min && Number(value) <= max;
}

function invalidQuery() {
  return Object.assign(new Error("Invalid query parameter"), { status: 400 });
}

module.exports = { validateQuery };
