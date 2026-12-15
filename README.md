# PennyFlow

A lightweight personal budget tracker built with vanilla HTML, CSS, and JavaScript.

## Features

- Monthly budget, spending, and remaining-balance overview
- Add and delete expenses with category and date
- Filter transactions by category
- Spending breakdown chart and category totals
- Budget and savings-goal setup
- Local smart insights based on this month's transactions
- Responsive dark interface
- Browser-local persistence using `localStorage`

## Run locally

No build step is required. Open `index.html` in a browser, or use a local static server:

```bash
python -m http.server 8000
```

Then open http://localhost:8000.

## Data and privacy

PennyFlow stores entries in the current browser's local storage. Data is not synced between browsers or devices. Clearing browser storage will remove locally saved entries. This first version does not connect to a bank or financial account.

## Deploy to Vercel

Import this repository into Vercel and deploy it as a static site. The project root is the repository root; no build command or output directory is required.

For GitHub Actions deployments, add these repository secrets under **Settings → Secrets and variables → Actions**:

- `VERCEL_TOKEN`
- `VERCEL_ORG_ID`
- `VERCEL_PROJECT_ID`

The workflow at `.github/workflows/vercel-deploy.yml` deploys the production build when changes are pushed to `main`, or when manually triggered. Connect the repository to the matching Vercel project first so its project settings are available to `vercel pull`.

## Stack

- HTML
- CSS
- Vanilla JavaScript
- Canvas API for the category chart
- Vercel
