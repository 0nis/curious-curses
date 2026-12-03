(function () {
  const TEXTURES = new URL("../assets/textures/", document.currentScript.src)
    .href;

  const ITEMS = {
    bone_meal: "Bone Meal",
    fermented_spider_eye: "Fermented Spider Eye",
    feather: "Feather",
    nautilus_shell: "Nautilus Shell",
    poppy: "Poppy",
    hay_block: "Hay Bale",
    lead: "Lead",
    honey_bottle: "Honey Bottle",
    rotten_flesh: "Rotten Flesh",
    nether_wart: "Nether Wart",
    blaze_powder: "Blaze Powder",
    redstone: "Redstone Dust",
    glowstone_dust: "Glowstone Dust",
    gunpowder: "Gunpowder",
    dragon_breath: "Dragon's Breath",
    arrow: "Arrow",
  };

  const POTIONS = {
    water: "Water Bottle",
    awkward: "Awkward Potion",
    giantism: "Potion of Giantism",
    diminution: "Potion of Diminution",
    avian: "Potion of the Avian",
    deep: "Potion of the Deep",
    pacifism: "Potion of Pacifism",
    mount: "Potion of the Mount",
    pet: "Potion of the Pet",
    allure: "Potion of Allure",
    stench: "Potion of the Stench",
  };

  const item = (id) => ({
    name: ITEMS[id] || id,
    src: TEXTURES + "item/" + id + ".png",
  });
  const potion = (id, kind = "potion") => {
    let name = POTIONS[id] || id;
    if (kind === "splash_potion") name = "Splash " + name;
    if (kind === "lingering_potion") name = "Lingering " + name;
    if (kind === "tipped_arrow") name = name.replace("Potion", "Arrow");
    return { name, src: TEXTURES + "potion/" + kind + "_" + id + ".png" };
  };

  const img = (thing, cls = "") =>
    `<img class="mc-item ${cls}" src="${thing.src}" alt="${thing.name}" title="${thing.name}" loading="lazy">`;

  // Slot positions in the brewing stand GUI, in GUI pixels (it's 176 x 82).
  const at = (x, y, w = 16, h = 16) =>
    `left:${(x / 176) * 100}%;top:${(y / 82) * 100}%;width:${(w / 176) * 100}%;height:${(h / 82) * 100}%`;
  const slot = (x, y, thing, cls = "") =>
    `<span class="brew-slot ${cls}" style="${at(x, y)}" data-tip="${thing.name}">${img(thing)}</span>`;

  function stand(input, ingredient, output) {
    const bottles = [
      [56, 51],
      [79, 58],
      [102, 51],
    ]
      .map(
        ([x, y]) =>
          slot(x, y, input, "brew-input") + slot(x, y, output, "brew-output"),
      )
      .join("");
    return `
      <div class="brew-stand" role="img" aria-label="${input.name} + ${ingredient.name} = ${output.name}">
        <span class="brew-bubbles" style="${at(63, 14, 12, 29)}"></span>
        <span class="brew-arrow" style="${at(97, 16, 9, 28)}"></span>
        <span class="brew-fuel" style="${at(60, 44, 18, 4)}"></span>
        ${slot(17, 17, item("blaze_powder"))}
        ${slot(79, 17, ingredient, "brew-ingredient")}
        ${bottles}
      </div>`;
  }

  function recipe(input, ingredient, output) {
    return `<div class="brew-recipe">
        <span>${img(input)} ${input.name}</span><span class="op">+</span>
        <span>${img(ingredient)} ${ingredient.name}</span><span class="op">→</span>
        <span>${img(output)} <strong>${output.name}</strong></span>
      </div>`;
  }

  function upgrades(id, strong) {
    const p = potion(id);
    const row = (add, from, to, note) =>
      `<tr><td>${img(add)} ${add.name}</td><td>${img(from)} ${from.name}</td><td>${img(to)} ${to.name}</td><td>${note}</td></tr>`;
    const rows = [
      row(item("redstone"), p, p, "Lasts 8:00 instead of 3:00"),
      strong ? row(item("glowstone_dust"), p, p, "Level II, lasts 1:30") : "",
      row(
        item("gunpowder"),
        p,
        potion(id, "splash_potion"),
        "Throw it at someone",
      ),
      row(
        item("dragon_breath"),
        potion(id, "splash_potion"),
        potion(id, "lingering_potion"),
        "Leaves a cloud behind",
      ),
    ];
    return `<div class="brew-upgrades-wrap"><table class="wikitable brew-upgrades">
        <thead><tr><th>Add</th><th>To</th><th>You get</th><th>Notes</th></tr></thead>
        <tbody>${rows.join("")}</tbody>
      </table></div>
      <p>Put 8 arrows around a ${potion(id, "lingering_potion").name} in a crafting table to get 8 ${potion(id, "tipped_arrow").name.replace("Arrow of", "Arrows of")}. ${img(potion(id, "tipped_arrow"))}</p>`;
  }

  function render() {
    document.querySelectorAll(".brew:not([data-done])").forEach((el) => {
      const input = potion(el.dataset.input || "awkward");
      const ingredient = item(el.dataset.ingredient);
      const output = potion(el.dataset.output);
      el.innerHTML =
        stand(input, ingredient, output) +
        recipe(input, ingredient, output) +
        (el.hasAttribute("data-compact")
          ? ""
          : upgrades(el.dataset.output, el.hasAttribute("data-strong")));
      el.dataset.done = "";
    });
  }

  if (typeof document$ !== "undefined") document$.subscribe(render);
  else document.addEventListener("DOMContentLoaded", render);
})();
