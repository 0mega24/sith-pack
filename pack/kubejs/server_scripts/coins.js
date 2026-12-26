// Coin exchange, shapeless, both ways: 9 bronze = 1 silver, 9 silver = 1 gold.
// No destructuring here: the Rhino engine of KubeJS has only part of ES6.
ServerEvents.recipes(event => {
  let exchange = (low, high) => {
    event.shapeless(`kubejs:${high}_coin`, [`9x kubejs:${low}_coin`]).id(`kubejs:coins/${low}_to_${high}`)
    event.shapeless(`9x kubejs:${low}_coin`, [`kubejs:${high}_coin`]).id(`kubejs:coins/${high}_to_${low}`)
  }
  exchange('bronze', 'silver')
  exchange('silver', 'gold')
})
