// For review only: sets how far each transition is, from the address (?tv=0.5&apart=0). Nothing follows the scroll yet.
const at = new URLSearchParams(location.search)
const sofa = document.querySelector('.sofa'), tv = Number(at.get('tv') ?? 1)
sofa.style.setProperty('--p', tv)
sofa.classList.toggle('moving', tv < 1)
sofa.classList.toggle('arrived', tv > 0.995)
for (const object of document.querySelectorAll('.object')) object.style.setProperty('--t', Number(at.get('apart') ?? 1))
document.querySelector('.apart').classList.toggle('whole', Number(at.get('apart') ?? 1) < 0.5)
