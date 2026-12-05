(() => {
  const productFormats = ["ean_13", "ean_8", "upc_a", "upc_e", "itf"];

  globalThis.hudaCanReadBarcodePhoto = () =>
    globalThis.isSecureContext &&
    typeof globalThis.BarcodeDetector === "function" &&
    typeof globalThis.createImageBitmap === "function";

  // An explicit click opens the platform photo picker. The image stays in this tab.
  globalThis.hudaReadBarcodePhoto = (onComplete) => {
    if (!globalThis.hudaCanReadBarcodePhoto()) {
      onComplete(null);
      return;
    }
    const input = document.createElement("input");
    input.type = "file";
    input.accept = "image/*";
    input.hidden = true;
    let finished = false;
    let timer;
    const finish = (barcode) => {
      if (finished) return;
      finished = true;
      clearTimeout(timer);
      input.remove();
      onComplete(barcode);
    };

    input.addEventListener("cancel", () => finish(null), { once: true });
    input.addEventListener("change", async () => {
      const file = input.files?.[0];
      if (!file || file.size > 20 * 1024 * 1024) {
        finish(null);
        return;
      }
      let bitmap;
      try {
        const supported = await globalThis.BarcodeDetector.getSupportedFormats();
        if (finished) return;
        const formats = productFormats.filter((format) => supported.includes(format));
        if (formats.length === 0) {
          finish(null);
          return;
        }
        bitmap = await globalThis.createImageBitmap(file);
        if (finished) return;
        const results = await new globalThis.BarcodeDetector({ formats }).detect(bitmap);
        const barcode = results.map((result) => result.rawValue)
          .find((value) => /^[0-9]{8,14}$/.test(value));
        finish(barcode ?? null);
      } catch {
        finish(null);
      } finally {
        bitmap?.close();
      }
    }, { once: true });

    document.body.append(input);
    timer = setTimeout(() => finish(null), 90_000);
    try {
      input.click();
    } catch {
      finish(null);
    }
  };
})();
