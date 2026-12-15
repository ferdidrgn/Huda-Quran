const assert = require("node:assert/strict");
const test = require("node:test");
const { validateQuery } = require("./query-policy");

const contentKeys = new Set(["page", "per_page", "audio", "translations", "tafsirs", "segments", "words", "word_fields"]);
const searchKeys = new Set(["mode", "query", "page", "size", "translation_ids"]);

function content(query) {
  return validateQuery(new URL(`https://example.test/?${query}`), contentKeys, false);
}

function search(query) {
  return validateQuery(new URL(`https://example.test/?${query}`), searchKeys, true);
}

test("accepts bounded content and search queries", () => {
  assert.equal(content("page=1&per_page=50&audio=7&translations=20,21&segments=true").get("translations"), "20,21");
  assert.equal(search("mode=quick&query=rahman&page=2&size=100").get("query"), "rahman");
});

test("rejects duplicate keys so upstream cannot reinterpret a validated first value", () => {
  assert.throws(() => content("per_page=10&per_page=10000"), { status: 400 });
  assert.throws(() => search("mode=quick&mode=admin&query=mercy"), { status: 400 });
});

test("rejects zero, oversized, and malformed pagination", () => {
  for (const query of ["per_page=0", "per_page=51", "page=0", "page=10001", "page=-1", "audio=0"]) {
    assert.throws(() => content(query), { status: 400 }, query);
  }
  for (const query of ["mode=quick&query=mercy&size=0", "mode=quick&query=mercy&size=101"]) {
    assert.throws(() => search(query), { status: 400 }, query);
  }
});

test("rejects blank search, malformed edition lists and boolean options", () => {
  assert.throws(() => search("mode=quick&query=%20%20"), { status: 400 });
  assert.throws(() => content("translations=1,abc"), { status: 400 });
  assert.throws(() => content("segments=maybe"), { status: 400 });
  assert.throws(() => content("word_fields=text_uthmani"), { status: 400 });
});
