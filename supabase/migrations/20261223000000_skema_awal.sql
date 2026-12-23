-- Kalaras: skema awal (PTD-Mobile bagian 7). Hanya tabel yang sudah dipakai aplikasi.
-- Pemilik baris = klaim `sub` pada JWT, sehingga berlaku untuk Supabase Auth maupun Firebase Auth.
-- Id acara dan tugas dibuat di aplikasi (teks), unik per pengguna.

create table public.pengguna (
  id                     text primary key default (auth.jwt() ->> 'sub'),
  nama                   text,
  zona_waktu             text not null default 'Asia/Jakarta',
  kapasitas_jam_per_hari numeric not null default 8  check (kapasitas_jam_per_hari > 0),
  tidur_min_jam          numeric not null default 7  check (tidur_min_jam >= 0),
  jeda_min_menit         integer not null default 30 check (jeda_min_menit >= 0),
  transit_menit          integer not null default 30 check (transit_menit >= 0)
);

create table public.tugas (
  pengguna_id      text not null default (auth.jwt() ->> 'sub'),
  id               text not null,
  judul            text not null,
  deadline         timestamptz not null,
  estimasi_jam_min numeric,
  estimasi_jam_maks numeric,
  status           text not null default 'belum' check (status in ('belum', 'selesai')),
  primary key (pengguna_id, id)
);

create table public.acara (
  pengguna_id text not null default (auth.jwt() ->> 'sub'),
  id          text not null,
  judul       text not null,
  kategori    text not null check (kategori in ('kuliah', 'organisasi', 'kerja', 'pribadi', 'tugas')),
  mulai       timestamptz not null,
  selesai     timestamptz not null,
  lokasi      text,
  status      text not null default 'aktif' check (status in ('aktif', 'draf')),
  aturan_ulang text, -- subset RRULE, mis. FREQ=WEEKLY;BYDAY=TU,TH
  tugas_id    text,
  fleksibel   boolean not null default false,
  primary key (pengguna_id, id),
  check (selesai > mulai),
  foreign key (pengguna_id, tugas_id) references public.tugas (pengguna_id, id) on delete cascade
);

create table public.checkin (
  pengguna_id text not null default (auth.jwt() ->> 'sub'),
  tanggal     date not null,
  tingkat     text not null check (tingkat in ('lega', 'lumayan_penuh', 'kewalahan')),
  primary key (pengguna_id, tanggal)
);

-- RLS: setiap pengguna hanya melihat dan mengubah barisnya sendiri.
alter table public.pengguna enable row level security;
alter table public.tugas    enable row level security;
alter table public.acara    enable row level security;
alter table public.checkin  enable row level security;

create policy pemilik on public.pengguna for all to authenticated
  using (id = (auth.jwt() ->> 'sub')) with check (id = (auth.jwt() ->> 'sub'));
create policy pemilik on public.tugas for all to authenticated
  using (pengguna_id = (auth.jwt() ->> 'sub')) with check (pengguna_id = (auth.jwt() ->> 'sub'));
create policy pemilik on public.acara for all to authenticated
  using (pengguna_id = (auth.jwt() ->> 'sub')) with check (pengguna_id = (auth.jwt() ->> 'sub'));
create policy pemilik on public.checkin for all to authenticated
  using (pengguna_id = (auth.jwt() ->> 'sub')) with check (pengguna_id = (auth.jwt() ->> 'sub'));

revoke all on public.pengguna, public.tugas, public.acara, public.checkin from anon;
grant select, insert, update, delete on public.pengguna, public.tugas, public.acara, public.checkin to authenticated;

-- "Hapus semua data saya" (PTD-Mobile bagian 12). Berjalan dengan hak pemanggil, jadi RLS tetap berlaku.
create function public.hapus_semua_data() returns void language sql security invoker set search_path = '' as $$
  delete from public.acara    where pengguna_id = (auth.jwt() ->> 'sub');
  delete from public.tugas    where pengguna_id = (auth.jwt() ->> 'sub');
  delete from public.checkin  where pengguna_id = (auth.jwt() ->> 'sub');
  delete from public.pengguna where id          = (auth.jwt() ->> 'sub');
$$;

revoke execute on function public.hapus_semua_data() from public, anon;
grant execute on function public.hapus_semua_data() to authenticated;
