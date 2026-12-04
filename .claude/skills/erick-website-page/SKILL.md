---
name: erick-website-page
description: >-
  Add or change a page of ERICK's public website under docs/ so that it is really deployed, indexed and linked.
  Use when adding a page or a folder to the site, renaming one, or when a page works locally but is missing or answers 404 on the live site.
---

# Website page

The site is GitHub Pages, deployed by `.github/workflows/deploy-website.yml` on every push to `main` that touches `docs/`.
The workflow does not publish `docs/` as it is: its "Prepare deploy directory" step copies named files and folders into `deploy/`, and every copy after the first ends in `|| true`.
So a page that is not named there is left out without an error, and the live site answers 404 for it.

Read `docs/AGENTS.md` first for the layout, responsiveness and writing rules.

## A new top-level page, `docs/<name>.html`

1. Start from the `<head>` of a sibling such as `docs/faq.html`: the Google tag snippet, the canonical link and `css/style.css`. Set the title, the description and the canonical link to the new page.
2. Add `cp docs/<name>.html deploy/ || true` to the workflow's copy step.
3. Add the page's `<url>` entry to both `docs/sitemap.xml` and `docs/sitemap-v2.xml`. The two files hold the same list, and `docs/robots.txt` names both.
4. Link it from the main navigation and the footer of the other pages. Link the homepage as `./`, not `index.html`.

## A new page in a folder that is copied whole

`docs/videos/`, `docs/images/`, `docs/css/`, `docs/js/`, `docs/documentation/` and `docs/v1/` are copied whole, so a new file there deploys with no workflow change.
It still needs its sitemap entries (step 3). From a subfolder the stylesheet is `../css/style.css` and the homepage is `../`.

## A new folder

Add `cp -r docs/<folder> deploy/<folder> || true` to the copy step.
A folder or file under `docs/` that the step does not name is not on the site.

## Check

- Before the pull request: open the page at a narrow phone width and at a desktop width.
- After the merge: the "Deploy Website to GitHub Pages" run is green, and `curl -sI https://vatsalunadkat.github.io/ERICKeyboard/<name>.html` answers 200.
- `docs/v1/` is the legacy site: leave it unless the task names it.
