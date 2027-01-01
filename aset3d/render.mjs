// GLB dari Sculta -> PNG transparan. Satu kamera dan satu lampu untuk semua aset.
// node render.mjs --w 580 --h 470 [--yaw 0] [--pitch 0] [--putih] [--datar] [--isi] a.glb a.png [b.glb b.png ...]
// Semua pasangan dalam satu pemanggilan memakai bingkai yang sama (bingkai jalan kapibara tidak bergoyang).
// --putih: warna bahan diabaikan, supaya aplikasi bisa mewarnainya sesuai tema.
// --datar: bayangan per sisi (low-poly). --isi: regangkan penuh; tanpa itu proporsional, menempel di bawah.
import { readFileSync, writeFileSync } from 'node:fs'
import { deflateSync, crc32 } from 'node:zlib'

const opsi = { w: 512, h: 512, yaw: 0, pitch: 0 }
const berkas = []
const argumen = process.argv.slice(2)
while (argumen.length) {
  const a = argumen.shift()
  if (['--putih', '--datar', '--isi'].includes(a)) opsi[a.slice(2)] = true
  else if (a.startsWith('--')) opsi[a.slice(2)] = Number(argumen.shift())
  else berkas.push([a, argumen.shift()])
}

const SS = 4 // supersampling
const LAMPU = satuan([-0.45, 0.72, 0.53])
const rad = (d) => (d * Math.PI) / 180

function satuan(v) {
  const p = Math.hypot(...v) || 1
  return v.map((x) => x / p)
}

function putar([x, y, z]) {
  const a = rad(opsi.yaw)
  const p = rad(opsi.pitch)
  const [x1, z1] = [x * Math.cos(a) - z * Math.sin(a), z * Math.cos(a) + x * Math.sin(a)]
  return [x1, y * Math.cos(p) - z1 * Math.sin(p), z1 * Math.cos(p) + y * Math.sin(p)]
}

const srgb = (l) => (l <= 0.0031308 ? 12.92 * l : 1.055 * l ** (1 / 2.4) - 0.055)

function baca(jalur) {
  const data = readFileSync(jalur)
  const panjangJson = data.readUInt32LE(12)
  const gltf = JSON.parse(data.subarray(20, 20 + panjangJson).toString())
  const biner = data.subarray(28 + panjangJson)
  const Jenis = { 5121: Uint8Array, 5123: Uint16Array, 5125: Uint32Array, 5126: Float32Array }
  const isi = (indeks) => {
    const { bufferView, byteOffset = 0, componentType, count, type } = gltf.accessors[indeks]
    const lebar = type === 'VEC3' ? 3 : 1
    const awal = (gltf.bufferViews[bufferView].byteOffset ?? 0) + byteOffset
    const salinan = biner.subarray(awal, awal + count * lebar * Jenis[componentType].BYTES_PER_ELEMENT)
    return new Jenis[componentType](new Uint8Array(salinan).buffer)
  }
  // Sculta memakai satu mesh untuk bentuk kembar; letaknya ada di node (TRS).
  return gltf.nodes
    .filter((node) => node.mesh !== undefined)
    .flatMap((node) => {
      if (node.matrix || node.children) throw new Error(`${jalur}: node matrix/anak belum didukung`)
      const geser = node.translation ?? [0, 0, 0]
      const skala = node.scale ?? [1, 1, 1]
      const [qx, qy, qz, qw] = node.rotation ?? [0, 0, 0, 1]
      const berotasi = ([x, y, z]) => {
        const t = [2 * (qy * z - qz * y), 2 * (qz * x - qx * z), 2 * (qx * y - qy * x)]
        return [
          x + qw * t[0] + qy * t[2] - qz * t[1],
          y + qw * t[1] + qz * t[0] - qx * t[2],
          z + qw * t[2] + qx * t[1] - qy * t[0],
        ]
      }
      return gltf.meshes[node.mesh].primitives.map((p) => {
        const warna = gltf.materials?.[p.material]?.pbrMetallicRoughness?.baseColorFactor ?? [0.8, 0.8, 0.8]
        const titik = isi(p.attributes.POSITION)
        const normal = isi(p.attributes.NORMAL)
        const tiga = (d, i) => [d[3 * i], d[3 * i + 1], d[3 * i + 2]]
        const jumlah = titik.length / 3
        return {
          warna: opsi.putih ? [1, 1, 1] : warna.slice(0, 3).map(srgb),
          titik: Array.from({ length: jumlah }, (_, i) =>
            putar(berotasi(tiga(titik, i).map((v, k) => v * skala[k])).map((v, k) => v + geser[k])),
          ),
          normal: Array.from({ length: jumlah }, (_, i) =>
            putar(satuan(berotasi(tiga(normal, i).map((v, k) => v / skala[k])))),
          ),
          indeks: isi(p.indices),
        }
      })
    })
}

const model = berkas.map(([glb]) => baca(glb))
const batas = [Infinity, -Infinity, Infinity, -Infinity]
for (const bagian of model.flat()) {
  for (const [x, y] of bagian.titik) {
    batas[0] = Math.min(batas[0], x)
    batas[1] = Math.max(batas[1], x)
    batas[2] = Math.min(batas[2], y)
    batas[3] = Math.max(batas[3], y)
  }
}
const [minX, maxX, minY, maxY] = batas
const [W, H] = [opsi.w * SS, opsi.h * SS]
let skalaX = W / (maxX - minX)
let skalaY = H / (maxY - minY)
if (!opsi.isi) skalaX = skalaY = Math.min(skalaX, skalaY)
const geserX = (W - (maxX - minX) * skalaX) / 2

function gambar(bagianModel) {
  const warnaPiksel = new Float32Array(W * H * 3)
  const dalam = new Float32Array(W * H).fill(-Infinity)
  for (const { warna, titik, normal, indeks } of bagianModel) {
    for (let t = 0; t < indeks.length; t += 3) {
      const sudut = [indeks[t], indeks[t + 1], indeks[t + 2]]
      const [a, b, c] = sudut.map((i) => {
        const [x, y, z] = titik[i]
        return [geserX + (x - minX) * skalaX, H - (y - minY) * skalaY, z]
      })
      const luas = (b[0] - a[0]) * (c[1] - a[1]) - (c[0] - a[0]) * (b[1] - a[1])
      if (Math.abs(luas) < 1e-9) continue
      let rata = null
      if (opsi.datar) {
        const [p, q, r] = sudut.map((i) => titik[i])
        const u = [0, 1, 2].map((k) => q[k] - p[k])
        const v = [0, 1, 2].map((k) => r[k] - p[k])
        rata = satuan([u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2], u[0] * v[1] - u[1] * v[0]])
      }
      const kiri = Math.max(0, Math.floor(Math.min(a[0], b[0], c[0])))
      const kanan = Math.min(W - 1, Math.ceil(Math.max(a[0], b[0], c[0])))
      const atas = Math.max(0, Math.floor(Math.min(a[1], b[1], c[1])))
      const bawah = Math.min(H - 1, Math.ceil(Math.max(a[1], b[1], c[1])))
      for (let y = atas; y <= bawah; y++) {
        for (let x = kiri; x <= kanan; x++) {
          const [px, py] = [x + 0.5, y + 0.5]
          const wa = ((b[0] - px) * (c[1] - py) - (c[0] - px) * (b[1] - py)) / luas
          const wb = ((c[0] - px) * (a[1] - py) - (a[0] - px) * (c[1] - py)) / luas
          const wc = 1 - wa - wb
          if (wa < 0 || wb < 0 || wc < 0) continue
          const z = wa * a[2] + wb * b[2] + wc * c[2]
          const i = y * W + x
          if (z <= dalam[i]) continue
          dalam[i] = z
          const n =
            rata ?? satuan([0, 1, 2].map((k) => wa * normal[sudut[0]][k] + wb * normal[sudut[1]][k] + wc * normal[sudut[2]][k]))
          const kena = Math.max(0, n[0] * LAMPU[0] + n[1] * LAMPU[1] + n[2] * LAMPU[2])
          // Aset putih tidak boleh mentok di 1: sisi terangnya harus tetap berbeda satu sama lain.
          const terang = opsi.putih ? 0.6 + 0.4 * kena : 0.62 + 0.46 * kena
          const kilau = opsi.putih ? 0 : 0.16 * kena ** 12
          for (let k = 0; k < 3; k++) {
            warnaPiksel[3 * i + k] = Math.min(1, warna[k] * terang + kilau)
          }
        }
      }
    }
  }
  const hasil = Buffer.alloc(opsi.h * (1 + opsi.w * 4))
  for (let y = 0; y < opsi.h; y++) {
    for (let x = 0; x < opsi.w; x++) {
      const jumlah = [0, 0, 0]
      let kena = 0
      for (let dy = 0; dy < SS; dy++) {
        for (let dx = 0; dx < SS; dx++) {
          const i = (y * SS + dy) * W + x * SS + dx
          if (dalam[i] === -Infinity) continue
          kena++
          for (let k = 0; k < 3; k++) jumlah[k] += warnaPiksel[3 * i + k]
        }
      }
      const o = y * (1 + opsi.w * 4) + 1 + x * 4
      if (!kena) continue
      for (let k = 0; k < 3; k++) hasil[o + k] = Math.round((jumlah[k] / kena) * 255)
      hasil[o + 3] = Math.round((kena / (SS * SS)) * 255)
    }
  }
  return hasil
}

function png(mentah) {
  const potong = (jenis, data) => {
    const isi = Buffer.concat([Buffer.from(jenis), data])
    const keluar = Buffer.alloc(isi.length + 8)
    keluar.writeUInt32BE(data.length, 0)
    isi.copy(keluar, 4)
    keluar.writeUInt32BE(crc32(isi), isi.length + 4)
    return keluar
  }
  const kepala = Buffer.alloc(13)
  kepala.writeUInt32BE(opsi.w, 0)
  kepala.writeUInt32BE(opsi.h, 4)
  kepala.set([8, 6], 8) // 8 bit, RGBA
  return Buffer.concat([
    Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]),
    potong('IHDR', kepala),
    potong('IDAT', deflateSync(mentah, { level: 9 })),
    potong('IEND', Buffer.alloc(0)),
  ])
}

berkas.forEach(([glb, keluar], i) => {
  const piksel = gambar(model[i])
  // Pemeriksaan minimum: model yang gagal tampil tidak boleh menimpa aset dengan gambar kosong.
  if (!piksel.some((nilai, k) => nilai && k % (1 + opsi.w * 4))) throw new Error(`${glb}: hasil render kosong`)
  writeFileSync(keluar, png(piksel))
})
