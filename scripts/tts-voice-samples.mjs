// Generates the pronunciation test set with every Polish Azure voice, at
// normal and slow speed, so the voices can be compared by ear.
//
//   node scripts/tts-voice-samples.mjs
//
// Reads AZURE_SPEECH_KEY and AZURE_SPEECH_REGION from the environment or .env.
// Writes MP3 files and tts-samples/index.html (gitignored). The SSML and the
// speeds are the same as the backend's (AzureSpeechSynthesizer, SpeechStyle).
import { mkdirSync, readFileSync, writeFileSync, existsSync } from 'node:fs'

const env = { ...process.env }
if (existsSync('.env')) {
  for (const line of readFileSync('.env', 'utf8').split(/\r?\n/)) {
    const m = line.match(/^\s*([A-Z_]+)\s*=\s*(.*)\s*$/)
    if (m && !env[m[1]]) env[m[1]] = m[2]
  }
}
const key = env.AZURE_SPEECH_KEY
const region = env.AZURE_SPEECH_REGION
if (!key || !region) {
  console.error('Set AZURE_SPEECH_KEY and AZURE_SPEECH_REGION in .env first.')
  process.exit(1)
}

const texts = [
  'Cześć, jak się masz?',
  'Dziękuję bardzo.',
  'Przepraszam, gdzie jest dworzec?',
  'Chciałbym zamówić kawę.',
  'Nie rozumiem tego słowa.',
  'Wczoraj byłem na uniwersytecie.',
  'Żółć, szczęście, źródło, przeziębienie.',
  'żółć', 'szczęście', 'źródło', 'przeziębienie',
]
const voices = ['pl-PL-ZofiaNeural', 'pl-PL-MarekNeural', 'pl-PL-AgnieszkaNeural']
const rate = (text, slow) =>
  text.includes(' ') ? (slow ? '-25%' : '0%') : slow ? '-35%' : '-10%'
const escape = (s) =>
  s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;').replace(/'/g, '&apos;')

// MPEG audio: every frame starts with 11 set bits. 48 kbit/s CBR -> 6000 bytes a second.
function checkMp3(buf) {
  let i = 0
  if (buf.subarray(0, 3).toString('latin1') === 'ID3') i = 10 + ((buf[6] << 21) | (buf[7] << 14) | (buf[8] << 7) | buf[9])
  const frameSync = buf[i] === 0xff && (buf[i + 1] & 0xe0) === 0xe0
  return { frameSync, seconds: buf.length / 6000 }
}

mkdirSync('tts-samples', { recursive: true })
const rows = []
let failures = 0
for (const text of texts) {
  const cells = []
  for (const voice of voices) {
    for (const slow of [false, true]) {
      const ssml = `<speak version="1.0" xmlns="http://www.w3.org/2001/10/synthesis" xml:lang="pl-PL"><voice name="${voice}"><lang xml:lang="pl-PL"><prosody rate="${rate(text, slow)}">${escape(text)}</prosody></lang></voice></speak>`
      const res = await fetch(`https://${region}.tts.speech.microsoft.com/cognitiveservices/v1`, {
        method: 'POST',
        headers: {
          'Ocp-Apim-Subscription-Key': key,
          'Content-Type': 'application/ssml+xml',
          'X-Microsoft-OutputFormat': 'audio-24khz-48kbitrate-mono-mp3',
          'User-Agent': 'PolishFlow-samples',
        },
        body: Buffer.from(ssml, 'utf8'),
      })
      const file = `${voice}-${slow ? 'slow' : 'normal'}-${texts.indexOf(text)}.mp3`
      if (!res.ok) {
        failures++
        console.log(`FAIL ${res.status} ${voice} ${slow ? 'slow' : 'normal'} "${text}"`)
        cells.push(`<td>HTTP ${res.status}</td>`)
        continue
      }
      const buf = Buffer.from(await res.arrayBuffer())
      writeFileSync(`tts-samples/${file}`, buf)
      const { frameSync, seconds } = checkMp3(buf)
      if (!frameSync || seconds < 0.3) failures++
      console.log(`${frameSync ? 'ok  ' : 'BAD '} ${seconds.toFixed(2)}s ${voice} ${slow ? 'slow  ' : 'normal'} "${text}"`)
      cells.push(`<td><audio controls preload="none" src="${file}"></audio><br><small>${seconds.toFixed(1)} s</small></td>`)
    }
  }
  rows.push(`<tr><th>${escape(text)}</th>${cells.join('')}</tr>`)
}
const head = voices.map((v) => `<th>${v}<br>normal</th><th>${v}<br>slow</th>`).join('')
writeFileSync(
  'tts-samples/index.html',
  `<!DOCTYPE html><meta charset="utf-8"><title>PolishFlow voice samples</title>
<style>body{font:14px system-ui;margin:24px}table{border-collapse:collapse}td,th{border:1px solid #ddd;padding:6px;text-align:left;vertical-align:top}audio{width:180px}</style>
<h1>Polish voice samples (${region})</h1><p>Listen and pick the most natural voice; set it as TTS_VOICE in .env.</p>
<table><tr><th>Text</th>${head}</tr>${rows.join('\n')}</table>`,
)
console.log(`\n${failures === 0 ? 'All samples generated.' : failures + ' problem(s).'} Open tts-samples/index.html`)
process.exit(failures === 0 ? 0 : 1)
