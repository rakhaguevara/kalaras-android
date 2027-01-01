// Membuat ulang semua PNG aplikasi dari model Sculta: node aset3d/buat.mjs
// SCULTA=<jalur sculta.mjs> memakai salinan lokal; tanpa itu npx mengunduh sculta-3d@0.6.0.
import { execFileSync, execSync } from 'node:child_process'
import { mkdirSync, mkdtempSync, readFileSync, writeFileSync } from 'node:fs'
import { tmpdir } from 'node:os'
import { join } from 'node:path'
import { fileURLToPath } from 'node:url'

const akar = fileURLToPath(new URL('.', import.meta.url))
const keluar = join(akar, '../app/src/main/res/drawable-nodpi')
const kerja = mkdtempSync(join(tmpdir(), 'aset3d-'))
mkdirSync(keluar, { recursive: true })

function glb(nama, model, awalan = '') {
  const skrip = join(kerja, `${nama}.sculta`)
  const hasil = join(kerja, `${nama}.glb`)
  writeFileSync(skrip, awalan + readFileSync(join(akar, 'model', `${model}.sculta`), 'utf8'))
  const argumen = ['eval', '--scene', '--out', hasil, skrip]
  if (process.env.SCULTA) execFileSync(process.execPath, [process.env.SCULTA, ...argumen], { stdio: 'pipe' })
  // npx di Windows adalah .cmd, jadi lewat shell; jalur dikutip supaya spasi tidak memecahnya.
  else execSync(`npx -y sculta-3d@0.6.0 ${argumen.map((a) => `"${a}"`).join(' ')}`, { stdio: 'pipe' })
  return hasil
}

function render(opsi, pasangan) {
  const berkas = pasangan.flatMap(([model, nama]) => [model, join(keluar, `${nama}.png`)])
  execFileSync(process.execPath, [join(akar, 'render.mjs'), ...opsi.split(' '), ...berkas], { stdio: 'inherit' })
}

const pose = (nama, mata, ayun) => [glb(nama, 'kapibara', `mata = ${mata}\nayun = ${ayun}\n`), nama]

render('--w 580 --h 470 --yaw 24 --pitch 9', [
  pose('kapibara_segar', 1, 0),
  pose('kapibara_segar_a', 1, 18),
  pose('kapibara_segar_b', 1, -18),
  pose('kapibara_biasa', 0.5, 0),
  pose('kapibara_biasa_a', 0.5, 18),
  pose('kapibara_biasa_b', 0.5, -18),
  [glb('kapibara_mengantuk', 'kapibara_tidur'), 'kapibara_mengantuk'],
])

// Putih berbayang: aplikasi mengalikannya dengan warna tema.
render('--w 1170 --h 540 --putih --datar --isi', [[glb('bukit_jauh', 'gunung_jauh'), 'bukit_jauh']])
render('--w 1170 --h 540 --putih --datar --isi', [[glb('bukit_dekat', 'gunung_dekat'), 'bukit_dekat']])
render('--w 360 --h 190 --putih', [[glb('awan', 'awan'), 'awan']])
render('--w 312 --h 54 --putih --datar --pitch 6 --isi', [[glb('rumput', 'rumput'), 'rumput']])
