$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$utf8 = [Text.UTF8Encoding]::new($false)
$consent = [IO.File]::ReadAllText((Join-Path $root 'app/src/main/java/com/example/myapplication/PrivacyConsent.kt'))
$versionMatch = [regex]::Match($consent, 'const val POLICY_VERSION = (\d+)')
if (!$versionMatch.Success) { throw 'Missing consent policy version' }
$version = $versionMatch.Groups[1].Value
$languages = @(
    @{Dir='values';Id='en'},
    @{Dir='values-ru';Id='ru'},
    @{Dir='values-es';Id='es'}
)
$articles = [Collections.Generic.List[string]]::new()
foreach ($language in $languages) {
    $path = Join-Path $root "app/src/main/res/$($language.Dir)/privacy.xml"
    [xml]$document = [IO.File]::ReadAllText($path)
    $node = $document.SelectSingleNode('/resources/string[@name="privacy_policy_body"]')
    if (!$node) { throw "Missing policy: $path" }
    $plain = $node.InnerText.Replace('\n', "`n").Replace("\'", "'").Replace('\"', '"')
    if ($plain -notmatch "(?m)^(Version|Версия|Versión) $version\b") {
        throw "Policy and consent versions differ: $path"
    }
    [IO.File]::WriteAllText((Join-Path $root "docs/privacy-policy-$($language.Id).txt"), $plain + "`n", $utf8)
    $escaped = [System.Net.WebUtility]::HtmlEncode($plain)
    $articles.Add('<article id="' + $language.Id + '" lang="' + $language.Id + '">' + $escaped + '</article>')
}
$html = @'
<!doctype html>
<html lang="en">
<head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Space Salvage — Privacy Policy</title>
<style>body{font:16px/1.65 system-ui,sans-serif;max-width:850px;margin:40px auto;padding:0 20px;color:#182b3e}nav{display:flex;gap:12px;align-items:center;flex-wrap:wrap}nav button{font:inherit;padding:5px 12px;border:1px solid #145c85;border-radius:6px;background:white;color:#145c85;cursor:pointer}nav button[aria-pressed="true"]{background:#145c85;color:white}article{white-space:pre-line;margin:36px 0}article[hidden]{display:none}a{color:#145c85}@media print{nav{display:none}}</style></head>
<body><nav aria-label="Policy language">
<button type="button" data-language="en" aria-pressed="true">English</button>
<button type="button" data-language="es" aria-pressed="false">Espa&#241;ol</button>
<button type="button" data-language="ru" aria-pressed="false">&#1056;&#1091;&#1089;&#1089;&#1082;&#1080;&#1081;</button>
<a href="mailto:alex.fitlin@gmail.com">alex.fitlin@gmail.com</a></nav>
'@
$articles[1] = $articles[1].Replace('<article id="ru"', '<article hidden id="ru"')
$articles[2] = $articles[2].Replace('<article id="es"', '<article hidden id="es"')
$footer = @'
<script>
const languages = ['en', 'es', 'ru'];
function selectLanguage(language) {
  if (!languages.includes(language)) language = 'en';
  document.documentElement.lang = language;
  for (const code of languages) {
    document.getElementById(code).hidden = code !== language;
    document.querySelector(`[data-language="${code}"]`).setAttribute('aria-pressed', String(code === language));
  }
}
document.querySelectorAll('[data-language]').forEach(button => button.addEventListener('click', () => {
  location.hash = button.dataset.language;
  selectLanguage(button.dataset.language);
}));
window.addEventListener('hashchange', () => selectLanguage(location.hash.slice(1)));
selectLanguage(location.hash.slice(1));
</script></body></html>
'@
[IO.File]::WriteAllText((Join-Path $root 'docs/privacy-policy.html'), $html + "`n" + ($articles -join "`n") + "`n" + $footer + "`n", $utf8)
