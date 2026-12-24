'use strict';

const $ = id => document.getElementById(id);
const course = $('course'), student = $('student'), enroll = $('enroll'), detail = $('detail');
let selection, panels, registration, solutions, results;
let revision = 0;

async function api(path, method = 'GET', body) {
  const response = await fetch('/api/' + path, {
    method,
    headers: body ? {'Content-Type': 'application/json'} : {},
    body: JSON.stringify(body)
  });
  if (response.status === 204) return;
  const data = await response.json();
  if (!response.ok) throw new Error(data.detail || 'Ошибка запроса');
  return data;
}

function el(tag, text, className) {
  const node = document.createElement(tag);
  if (text != null) node.textContent = text;
  if (className) node.className = className;
  return node;
}

function notify(text, error = false) {
  const box = $('notice');
  box.hidden = !text;
  box.className = error ? 'error' : '';
  box.textContent = text || '';
  if (text) box.scrollIntoView({block: 'nearest'});
}

function action(fn) {
  return async event => {
    event?.preventDefault();
    notify('');
    const button = event?.submitter;
    if (button) button.disabled = true;
    try {
      await fn();
    } catch (e) {
      notify(e.message, true);
    } finally {
      if (button) button.disabled = false;
    }
  };
}

function date(value) {
  return new Date(value).toLocaleString('ru-RU', {day:'numeric', month:'long', hour:'2-digit', minute:'2-digit'});
}

async function start() {
  const [courses, users] = await Promise.all([api('courses'), api('users')]);
  courses.forEach(c => course.add(new Option(c.title, c.id)));
  users.filter(u => u.role === 'STUDENT').forEach(u => student.add(new Option(u.name, u.id)));
  if (!course.value || !student.value) {
    $('title').textContent = 'Нет курсов или студентов';
    $('description').textContent = 'Добавьте их через API или запустите деморежим на пустой базе.';
    return;
  }
  course.onchange = student.onchange = action(() => load(false));
  enroll.onclick = action(async () => {
    if (registration && !confirm('Отписаться от курса? Ваши решения и результаты сохранятся.')) return;
    await api('courses/' + course.value + '/enrollments/' + student.value, registration ? 'DELETE' : 'POST');
    await load(true);
  });
  await load(false);
}

async function load(keep) {
  const token = ++revision;
  const user = 'users/' + student.value;
  enroll.hidden = true;
  detail.replaceChildren();
  $('program').replaceChildren();
  const [data, memberships, works, attempts] = await Promise.all([
    api('courses/' + course.value), api(user + '/courses'), api(user + '/submissions'), api(user + '/results')
  ]);
  if (token !== revision) return;
  solutions = works;
  results = attempts;
  const c = data.course;
  registration = memberships.find(r => r.course.id === c.id);
  $('title').textContent = c.title;
  $('category').textContent = [c.category.name, ...c.tags.map(t => t.name)].join('   /   ');
  $('description').textContent = c.description || '';
  $('teacher').textContent = 'Преподаватель  ·  ' + c.teacher.name;
  enroll.hidden = false;
  enroll.textContent = registration ? 'Отписаться' : 'Записаться';
  panels = [];
  for (const m of data.modules) {
    $('program').append(el('h3', m.orderIndex + '. ' + m.title));
    m.lessons.forEach((lesson, i) => addPanel(lesson, String(i + 1).padStart(2, '0'), false));
    if (m.quiz) addPanel(m.quiz, 'Тест', true);
  }
  const tasks = panels.flatMap(p => p.item.assignments || []);
  const done = tasks.filter(t => solutions.some(s => s.assignment.id === t.id)).length;
  const state = !registration ? 'Вы не записаны' : registration.status === 'ACTIVE' ? 'Вы записаны' : 'Курс завершён';
  $('summary').textContent = state + '   ·   Сдано заданий ' + done + ' из ' + tasks.length;
  if (!keep || !panels[selection]) selection = 0;
  if (panels.length) await openPanel(selection);
  else detail.textContent = 'Преподаватель ещё не добавил занятия.';
}

function addPanel(item, number, isQuiz) {
  const index = panels.length;
  const button = el('button');
  button.append(el('span', number), document.createTextNode(item.title || item.name));
  button.onclick = action(() => openPanel(index));
  $('program').append(button);
  panels.push({item, button, isQuiz});
}

async function openPanel(index) {
  selection = index;
  const {item, isQuiz} = panels[index];
  const token = ++revision;
  panels.forEach(({button}, i) => {
    if (i === index) button.setAttribute('aria-current', 'step');
    else button.removeAttribute('aria-current');
  });
  const active = registration?.status === 'ACTIVE';
  detail.replaceChildren(el('div', isQuiz ? 'Проверка знаний' : 'Урок' +
    (item.scheduledAt ? '   /   ' + date(item.scheduledAt) : ''), 'eyebrow'), el('h2', item.title || item.name));
  if (isQuiz) {
    const quiz = await api('quizzes/' + item.id);
    if (token !== revision) return;
    renderQuiz(quiz, active);
  } else {
    detail.append(el('p', item.content));
    if (item.videoUrl && /^https?:\/\//i.test(item.videoUrl)) {
      const link = el('a', 'Открыть видеоматериал');
      link.href = item.videoUrl;
      link.target = '_blank';
      link.rel = 'noopener noreferrer';
      detail.append(link);
    }
    item.assignments.forEach(t => renderTask(t, active));
  }
  if (!active) detail.append(el('p', registration ? 'Курс завершён.' : 'Запишитесь, чтобы отправлять работы и проходить тесты.'));
  if (index + 1 < panels.length) {
    const next = el('button', 'Далее  →', 'outline');
    next.onclick = action(() => openPanel(index + 1));
    const section = el('section');
    section.append(next);
    detail.append(section);
  }
  if (matchMedia('(max-width: 830px)').matches && document.activeElement.tagName === 'BUTTON') {
    detail.scrollIntoView({block:'start'});
  }
}

function renderTask(task, active) {
  const block = el('section');
  block.append(el('div', 'Практика   /   до ' + task.maxScore + ' баллов', 'eyebrow'),
    el('h3', task.title), el('p', task.description));
  if (task.dueDate) block.append(el('small', 'Срок сдачи до ' + date(task.dueDate)));
  const work = solutions.find(s => s.assignment.id === task.id);
  if (work) {
    const grade = work.score == null ? 'На проверке' : 'Оценка ' + work.score + ' из ' + task.maxScore;
    block.append(el('div', [grade, work.content, work.feedback].filter(Boolean).join('\n'), 'result'));
  } else if (active && task.dueDate && Date.parse(task.dueDate) < Date.now()) {
    block.append(el('p', 'Срок сдачи истёк.'));
  } else if (active) {
    const form = el('form'), answer = el('textarea');
    answer.placeholder = 'Введите решение или ссылку на работу';
    answer.setAttribute('aria-label', 'Решение');
    answer.required = true;
    answer.maxLength = 50000;
    form.append(answer, el('button', 'Отправить решение'));
    form.onsubmit = action(async () => {
      await api('assignments/' + task.id + '/submit', 'POST', {studentId: +student.value, content: answer.value});
      await load(true);
      notify('Работа отправлена на проверку.');
    });
    block.append(form);
  }
  detail.append(block);
}

function renderQuiz(quiz, active) {
  const past = results.filter(r => r.quiz.id === quiz.id);
  if (past.length) detail.append(el('div', 'Результаты попыток   ·   ' + past.map(r => r.score + '%').join(', '), 'result'));
  if (!active) return;
  const form = el('form');
  for (const q of quiz.questions) {
    const group = el('fieldset'), multiple = q.type === 'MULTIPLE_CHOICE';
    group.append(el('legend', q.text), el('small', multiple ? 'Выберите все подходящие варианты' : 'Выберите один вариант'));
    for (const option of q.options) {
      const label = el('label'), box = el('input');
      box.type = multiple ? 'checkbox' : 'radio';
      box.name = String(q.id);
      box.value = option.id;
      label.append(box, document.createTextNode(option.text));
      group.append(label);
    }
    form.append(group);
  }
  form.append(el('button', 'Проверить ответы'));
  form.onsubmit = action(async () => {
    const data = new FormData(form);
    const answers = quiz.questions.map(q => ({questionId: q.id, optionIds: data.getAll(String(q.id)).map(Number)}));
    if (answers.some(a => !a.optionIds.length)) throw new Error('Ответьте на каждый вопрос.');
    const result = await api('quizzes/' + quiz.id + '/attempts', 'POST', {studentId: +student.value, answers});
    await load(true);
    notify('Ваш результат — ' + result.score + '%');
  });
  detail.append(form);
}

action(start)();
