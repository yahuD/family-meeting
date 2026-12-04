const puppeteer = require('puppeteer');
const path = require('path');

(async () => {
  const browser = await puppeteer.launch({ headless: true, args: ['--no-sandbox'] });
  const page = await browser.newPage();
  const htmlPath = 'file:///' + path.resolve('docs/competition-intro.html').split(path.sep).join('/');
  await page.goto(htmlPath, { waitUntil: 'networkidle0' });
  await page.pdf({
    path: 'docs/competition-intro.pdf',
    format: 'A4',
    margin: { top: '20mm', right: '18mm', bottom: '20mm', left: '18mm' },
    printBackground: true
  });
  await browser.close();
  console.log('PDF generated: docs/competition-intro.pdf');
})();
