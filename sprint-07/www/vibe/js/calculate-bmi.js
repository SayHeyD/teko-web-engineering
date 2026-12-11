/**
 * Formats a date as dd.MM.yyyy, the date format agreed on for the REST API.
 */
function formatApiDate(date) {
  const dd = String(date.getDate()).padStart(2, '0');
  const mm = String(date.getMonth() + 1).padStart(2, '0');
  return `${dd}.${mm}.${date.getFullYear()}`;
}

function showSaveStatus(statusDiv, alertClass, message) {
  statusDiv.innerHTML = '';
  const alert = document.createElement('div');
  alert.className = `alert ${alertClass} mb-0`;
  alert.setAttribute('role', 'alert');
  alert.textContent = message;
  statusDiv.appendChild(alert);
}

function initCalculateBmi() {
  const form = document.getElementById('bmi-form');
  if (!form) {
    return;
  }

  const loginInput = document.getElementById('login');
  const heightInput = document.getElementById('height');
  const weightInput = document.getElementById('weight');
  const resultDiv = document.getElementById('result');
  const saveBtn = document.getElementById('save-btn');
  const saveStatus = document.getElementById('save-status');

  if (form.dataset.initialized === 'true') {
    return;
  }
  form.dataset.initialized = 'true';

  // Height and weight of the last successful calculation; only these values can be saved
  let lastMeasurement = null;

  // Changing a value invalidates the shown result, so it has to be calculated again before saving
  [heightInput, weightInput].forEach((input) => {
    input.addEventListener('input', () => {
      lastMeasurement = null;
      saveBtn.disabled = true;
    });
  });

  form.addEventListener('submit', (event) => {
    event.preventDefault();
    saveStatus.innerHTML = '';

    const heightVal = parseFloat(heightInput.value.trim());
    const weightVal = parseFloat(weightInput.value.trim());

    if (isNaN(heightVal) || isNaN(weightVal) || heightVal <= 0 || weightVal <= 0) {
      lastMeasurement = null;
      saveBtn.disabled = true;
      resultDiv.className = 'mt-4';
      resultDiv.innerHTML = `
        <div class="alert alert-danger d-flex align-items-center mb-0" role="alert">
          <div>Please provide valid positive values for height and weight.</div>
        </div>
      `;
      return;
    }

    const heightM = heightVal / 100;
    const bmi = weightVal / (heightM * heightM);

    let bmiClass = '';
    let bmiCategory = '';
    let alertClass = '';

    if (bmi < 16) {
      bmiClass = 'severe-underweight';
      bmiCategory = 'Severely underweight';
      alertClass = 'alert-danger';
    } else if (bmi < 18.5) {
      bmiClass = 'underweight';
      bmiCategory = 'Underweight';
      alertClass = 'alert-warning';
    } else if (bmi < 25) {
      bmiClass = 'normal';
      bmiCategory = 'Normal weight';
      alertClass = 'alert-success';
    } else if (bmi < 30) {
      bmiClass = 'overweight';
      bmiCategory = 'Overweight';
      alertClass = 'alert-warning';
    } else if (bmi < 35) {
      bmiClass = 'obese';
      bmiCategory = 'Obese';
      alertClass = 'alert-danger';
    } else {
      bmiClass = 'severe-obesity';
      bmiCategory = 'Severely obese';
      alertClass = 'alert-danger';
    }

    resultDiv.className = `mt-4 bmi-result ${bmiClass}`;
    resultDiv.innerHTML = `
      <div class="alert ${alertClass} bmi-result-card p-3 shadow-sm mb-0">
        <h5 class="alert-heading fw-bold mb-2">Result</h5>
        <p class="mb-1">Your calculated BMI is <strong class="fs-5">${bmi.toFixed(2)}</strong>.</p>
        <p class="mb-0">Category: <strong class="badge bg-dark fs-6">${bmiCategory}</strong></p>
      </div>
    `;

    lastMeasurement = { height: heightVal, weight: weightVal };
    saveBtn.disabled = false;
  });

  saveBtn.addEventListener('click', async () => {
    if (!lastMeasurement) {
      return;
    }

    const login = loginInput.value.trim();
    if (!login) {
      showSaveStatus(saveStatus, 'alert-danger', 'Please enter your login to save the measurement.');
      loginInput.focus();
      return;
    }

    saveBtn.disabled = true;
    try {
      const stored = await saveMeasurement({
        date: formatApiDate(new Date()),
        user: login,
        height: lastMeasurement.height,
        weight: lastMeasurement.weight
      });
      showSaveStatus(saveStatus, 'alert-success',
        `Measurement of ${stored.date} saved for "${stored.user}".`);
      // Prevent saving the same measurement twice
      lastMeasurement = null;
    } catch (error) {
      console.error('Error saving measurement:', error);
      showSaveStatus(saveStatus, 'alert-danger', `The measurement could not be saved: ${error.message}`);
      saveBtn.disabled = false;
    }
  });
}

document.addEventListener('DOMContentLoaded', initCalculateBmi);
