// Ability Totems and Bottles count experience points, but levels from quests come without points. Opening one counts the
// points of all levels first. Otherwise a power looks too expensive, and taking one costs far more levels than it should.
const $AbilityHelpers = Java.loadClass('org.cyclops.everlastingabilities.ability.AbilityHelpers')
ItemEvents.rightClicked(['everlastingabilities:ability_totem', 'everlastingabilities:ability_bottle'], event => {
  const p = event.player
  const points = $AbilityHelpers.getExperienceForLevel(p.experienceLevel) + Math.round(p.experienceProgress * p.xpNeededForNextLevel)
  if (points != p.totalExperience) p.setXp(points)
})
