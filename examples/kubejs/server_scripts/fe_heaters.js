// Własne parametry grzejników FE / custom settings of the FE heaters
ServerEvents.recipes(event => {
  event.remove({ id: 'feheaters:fuel/energy' })
  event.custom({
    type: 'tconstruct:melting_fuel',
    fluid: { fluid: 'feheaters:energy', amount: 4000 }, // FE pobierane naraz / FE taken at once
    duration: 10,      // na ile jednostek ciepła starcza / units of heat it gives
    temperature: 2000, // najwyższa temperatura topienia / highest melting temperature
    rate: 30           // szybkość: lawa 10, płomienna krew 15 / speed: lava 10, blazing blood 15
  }).id('feheaters:fuel/energy_custom')
})
