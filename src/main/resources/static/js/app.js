(() => {
  const specialty = document.querySelector('#especialidadId');
  const doctor = document.querySelector('#medicoId');
  const date = document.querySelector('#fechaCita');
  const time = document.querySelector('#horaCita');
  const message = document.querySelector('#availabilityMessage');
  if (!specialty || !doctor || !date || !time) return;

  const updateDoctors = () => {
    const selected = specialty.value;
    let count = 0;
    [...doctor.options].slice(1).forEach(option => {
      const visible = selected && option.dataset.especialidad === selected;
      option.hidden = !visible;
      if (visible) count++;
    });
    doctor.value = '';
    doctor.disabled = !count;
    doctor.options[0].textContent = count ? 'Selecciona un médico' : (selected ? 'No hay médicos en esta especialidad' : 'Primero selecciona una especialidad');
    updateAvailability();
  };

  const updateAvailability = async () => {
    time.replaceChildren(new Option('Selecciona médico y fecha', ''));
    time.disabled = true;
    message.textContent = '';
    if (!doctor.value || !date.value) return;
    time.options[0].textContent = 'Consultando horarios…';
    try {
      const params = new URLSearchParams({ medicoId: doctor.value, fecha: date.value });
      const response = await fetch(`/api/citas/disponibilidad?${params}`);
      const data = await response.json();
      if (!response.ok) throw new Error(data.error || 'No se pudo consultar la disponibilidad.');
      time.replaceChildren(new Option(data.length ? 'Elige un horario' : 'No hay horarios disponibles', ''));
      data.forEach(value => time.add(new Option(value.slice(0, 5), value.slice(0, 5))));
      time.disabled = data.length === 0;
      if (!data.length) message.textContent = 'Prueba con otra fecha o médico.';
    } catch (error) {
      time.replaceChildren(new Option('No se pudo cargar la disponibilidad', ''));
      message.textContent = error.message;
    }
  };
  specialty.addEventListener('change', updateDoctors);
  doctor.addEventListener('change', updateAvailability);
  date.addEventListener('change', updateAvailability);
})();
