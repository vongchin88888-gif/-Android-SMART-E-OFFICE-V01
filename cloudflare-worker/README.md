# LHSE Smart Office — Cloudflare Workers Deployment Guide (ຄູ່ມື Deploy ຂຶ້ນ Cloudflare)

This folder contains the deployable Cloudflare Workers edge caching and Firebase Auth proxy backend (`lhse-smart-office-edge-proxy`) pre-configured for your Firebase project and Cloud Firestore database.

## ວິທີທີ 1: Deploy ອັດຕະໂນມັດຜ່ານ Cloudflare Dashboard + GitHub (ແນະນຳ / Recommended)

1. ໃນ **AI Studio**, ກົດເມນູ **Settings -> Push to GitHub** ເພື່ອສົ່ງໂປຣເຈັກນີ້ຂຶ້ນ GitHub repository ຂອງທ່ານ.
2. ເຂົ້າໄປທີ່ **Cloudflare Dashboard -> Workers & Pages -> Create -> Workers -> Import a repository**.
3. ເລືອກ GitHub repository ທີ່ຫາກໍ Push ຂຶ້ນ, ແລ້ວຕັ້ງຄ່າ:
   - **Root directory**: `cloudflare-worker`
   - **Deploy command**: `npx wrangler deploy`
4. ກົດ **Save and Deploy** — ທ່ານຈະໄດ້ URL ແບບ `https://lhse-smart-office-edge-proxy.<your-subdomain>.workers.dev`.

## ວິທີທີ 2: Deploy ຈາກຄອມພິວເຕີດ້ວຍ Wrangler CLI

1. ໃນ **AI Studio**, ກົດ **Export / Download ZIP** ແລ້ວແຕກໄຟລ໌.
2. ເປີດ Terminal ແລ້ວລັນຄຳສັ່ງ:
   ```bash
   cd cloudflare-worker
   npm install
   npx wrangler login
   npx wrangler deploy
   ```

## ວິທີທີ 3: Deploy ອັດຕະໂນມັດດ້ວຍ GitHub Actions

1. Push ໂປຣເຈັກຂຶ້ນ GitHub ຈາກ AI Studio.
2. ໃນ GitHub Repository -> **Settings -> Secrets and variables -> Actions**, ເພີ່ມ 2 Secrets:
   - `CLOUDFLARE_API_TOKEN` (ສ້າງຈາກ Cloudflare -> My Profile -> API Tokens -> Template: **Edit Cloudflare Workers**)
   - `CLOUDFLARE_ACCOUNT_ID` (ຢູ່ໃນ Cloudflare Dashboard -> Workers & Pages -> ແຖບຂວາມື)
3. ໄປທີ່ແຖບ **Actions -> Deploy Cloudflare Worker -> Run workflow**.

## ຂັ້ນຕອນສຸດທ້າຍ: ເຊື່ອມຕໍ່ແອັບ Android ກັບ Cloudflare Worker

1. ທົດສອບເປີດ `https://<your-worker-url>/v1/health` ໃນ browser ໃຫ້ເຫັນ `"status": "OK"`.
2. ກັບມາທີ່ **AI Studio -> ແຜງ Secrets** ແລ້ວຕັ້ງຄ່າ:
   - Key: `CLOUDFLARE_WORKER_BASE_URL`
   - Value: `https://lhse-smart-office-edge-proxy.<your-subdomain>.workers.dev`
3. ເປີດແອັບ **LHSE Smart Office** -> ໄປທີ່ແຜງ **Cloud Sync Center -> ແຖບ Edge CF** -> ກົດ **Probe Cloudflare Worker Health** ແລະ **Verify Token**.
