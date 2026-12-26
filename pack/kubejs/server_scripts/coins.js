// Coin exchange, shapeless, both ways: nine of a coin are one of the next.
// No destructuring here: the Rhino engine of KubeJS has only part of ES6.
ServerEvents.recipes(event => {
  let exchange = (low, high) => {
    event.shapeless(`kubejs:${high}_coin`, [`9x kubejs:${low}_coin`]).id(`kubejs:coins/${low}_to_${high}`)
    event.shapeless(`9x kubejs:${low}_coin`, [`kubejs:${high}_coin`]).id(`kubejs:coins/${high}_to_${low}`)
  }
  exchange('bronze', 'silver')
  exchange('silver', 'gold')
  exchange('gold', 'platinum')
  exchange('platinum', 'kyber')
  exchange('kyber', 'infinity')
})
