(() => {
  const filter = () => {
    // la scheda è il blocco più grande che contiene una sola copertina
    const covers = e => new Set([...e.querySelectorAll('a[href]')]
      .filter(a => a.querySelector('img')).map(a => a.href)).size;
    const cards = [...new Set([...document.querySelectorAll('a[href] img')].map(img => {
      let c = img.closest('a');
      while (c.parentElement && c.parentElement !== document.body &&
             covers(c.parentElement) === 1 && !c.parentElement.querySelector('input')) c = c.parentElement;
      return c;
    }))];
    const isIta = c => {
      const marks = [c, ...c.querySelectorAll('a,img,[title]')]
        .map(e => [e.title, e.alt, e.getAttribute('href'), e.getAttribute('src')].join(' '));
      const t = [c.innerText, ...marks].join(' ').replace(/sub[ ._-]*(ita|italy)/gi, '');
      return /(^|[^a-z])(ita|italy|italia|italiano|italiana)($|[^a-z])/i.test(t);
    };
    if (cards.some(isIta)) cards.forEach(c => { if (!isIta(c)) c.style.setProperty('display','none','important'); });
  };
  filter();
  let timer;
  new MutationObserver(() => { clearTimeout(timer); timer = setTimeout(filter, 400); })
    .observe(document.body, { childList: true, subtree: true });
})()