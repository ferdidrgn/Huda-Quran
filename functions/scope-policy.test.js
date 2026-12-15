const assert = require("node:assert/strict");
const test = require("node:test");
const { contentScopeForRoute } = require("./scope-policy");

test("requests only the scope for each allowed Content API family", () => {
  assert.equal(contentScopeForRoute("content/api/v4/chapters"), "content.quran.read");
  assert.equal(contentScopeForRoute("content/api/v4/verses/by_chapter/1"), "content.quran.read");
  assert.equal(contentScopeForRoute("content/api/v4/resources/recitations"), "content.audio.read");
  assert.equal(contentScopeForRoute("content/api/v4/resources/chapter_reciters"), "content.audio.read");
  assert.equal(contentScopeForRoute("content/api/v4/chapter_recitations/7/1"), "content.audio.read");
  assert.equal(contentScopeForRoute("content/api/v4/resources/translations"), "content.translations.read");
  assert.equal(contentScopeForRoute("content/api/v4/resources/tafsirs"), "content.tafsirs.read");
});
