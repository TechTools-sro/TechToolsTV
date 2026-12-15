// Remote-control fixes for the server's pages. Runs every time a page is shown: that can be twice
// per page and before <main> exists, so it waits for <main> and is safe to run again.
(function () {
  var main = document.querySelector('main');
  if (!main) return;
  function lastKey(listPath) { return 'streamer-last:' + listPath; }

  if (!window.streamerPage) {
    window.streamerPage = true;

    window.addEventListener('keydown', function (e) {
      // The language menu opens on ArrowDown and keeps the focus inside itself. Hide arrow keys
      // from the page, but never preventDefault: moving the focus is the WebView's own default action.
      if (e.key && e.key.indexOf('Arrow') === 0) {
        e.stopImmediatePropagation();
      } else if (e.key === 'Enter' && e.target.streamerOnOk && e.target.readOnly) {
        // Focusing the now editable box again is what opens the keyboard.
        e.preventDefault();
        e.target.readOnly = false;
        e.target.focus();
      }
    }, true);

    document.addEventListener('focusout', function (e) {
      if (e.target.streamerOnOk) e.target.readOnly = true;
    });

    // From one episode to the next, replace the history entry, so one Back leads to the list.
    document.addEventListener('click', function (e) {
      if (e.defaultPrevented || !document.getElementById('player')) return;
      var link = e.target.closest && e.target.closest('main a[href]:not(.back-link)');
      if (!link) return;
      e.preventDefault();
      location.replace(link.href);
    });

    // A sticky header is always nearby, so Up jumps to it instead of the row above.
    var style = document.createElement('style');
    style.textContent = 'header{position:static!important}';
    (document.head || document.documentElement).appendChild(style);
  }

  // A focused search box would open the keyboard by itself and hold the arrow keys. Read-only it
  // does neither, until OK. Inputs the page made read-only itself stay that way.
  Array.prototype.forEach.call(document.querySelectorAll('input'), function (input) {
    if ('streamerOnOk' in input) return;
    input.streamerOnOk = !input.readOnly;
    input.readOnly = true;
  });

  // Tell the list this page came from what was watched last, so it focuses that on the way back.
  var back = main.querySelector('a.back-link');
  if (back) {
    try { sessionStorage.setItem(lastKey(back.pathname), location.pathname); } catch (err) { /* storage off */ }
  }

  // First focus, only when nothing has it yet.
  var active = document.activeElement;
  if (active && active !== document.body) return;
  // On a watch page an impatient OK while the film loads would open another episode.
  if (document.getElementById('player')) return;

  function visible(el) { return el.getClientRects().length > 0; }
  var target = null;
  var last = null;
  try { last = sessionStorage.getItem(lastKey(location.pathname)); } catch (err) { /* storage off */ }
  if (last) {
    target = Array.prototype.find.call(main.querySelectorAll('a[href]'), function (a) {
      return a.pathname === last && visible(a);
    });
  }
  if (!target) {
    target = Array.prototype.find.call(
      main.querySelectorAll('a[href]:not(.back-link), button:not(.back-link)'), visible);
  }
  if (target) target.focus();
})();
