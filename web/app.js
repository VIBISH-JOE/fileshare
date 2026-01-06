function send() {
  const file = document.getElementById("file").value;
  const ip = document.getElementById("ip").value;

  fetch("/send", {
    method: "POST",
    body: file + "|" + ip
  });
}

setInterval(() => {
  fetch("/status")
    .then(r => r.json())
    .then(s => {
      document.getElementById("state").innerText = s.state;
      document.getElementById("bar").value = s.progress;
    });
}, 1000);
