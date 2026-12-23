import io, json, pathlib, urllib.request, zipfile
# Extension Sukoon (Apache-2.0, https://github.com/ruwadgroup/sukoon), adaptée à GeckoView
url = "https://github.com/ruwadgroup/sukoon/releases/download/v0.2.0-alpha/sukoon-extension.zip"
out = pathlib.Path("app/src/main/assets/filtre")
zipfile.ZipFile(io.BytesIO(urllib.request.urlopen(url).read())).extractall(out)
m = json.loads((out / "manifest.json").read_text())
m["browser_specific_settings"] = {"gecko": {"id": "filtre@seyali.fr"}}
m["background"] = {"scripts": ["background.js"], "type": "module"}
m.pop("minimum_chrome_version", None)
(out / "manifest.json").write_text(json.dumps(m, indent=2))
lic = "https://raw.githubusercontent.com/ruwadgroup/sukoon/v0.2.0-alpha/LICENSE"
(out / "LICENSE-sukoon.txt").write_bytes(urllib.request.urlopen(lic).read())
