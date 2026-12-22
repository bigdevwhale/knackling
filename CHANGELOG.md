# Changelog

<!--
Telegram: end each version's section with a hidden block for the StillCraft chat. Start it with a
line "<!-- tg", then 2-4 short lines in Russian for users (what is new, what is fixed), no markdown,
then close it like any HTML comment. The release notes carry it, and the chat bot posts those lines.
-->

## [1.5.1] - 2026-12-22

### Fixed
- **A session is no longer lost behind the camera (#20):** if the phone closes the app while the camera is open, the form comes back with the photo and everything typed in.
- **The timed minutes are kept until the session is saved or cancelled.** Back from the form returns to the stopped clock: go on, finish again or cancel.
- The «paused» tag in the workshop is readable in the dark theme.

<!-- tg
Занятие больше не пропадает после фото: даже если телефон закрыл приложение, форма вернётся со снимком и всем, что вы успели записать
Время с таймера хранится, пока вы не сохраните или не отмените занятие
-->

## [1.5.0] - 2026-12-11

### Added
- **Several photos to a session (#17):** up to 8, from the camera one by one or a few at once from the gallery. The journal shows how many, and the showcase hangs every one of them.
- **Cropping a photo (#18):** a shot from the camera opens straight in a crop frame (drag the corners or move it whole); any photo can be cropped later by tapping it.

<!-- tg
К занятию можно приложить несколько фото – до восьми, и все они висят на витрине
Фото можно обрезать: снимок с камеры сразу открывается в рамке, а любое другое – по нажатию
-->

## [1.4.0] - 2026-12-02

### Added
- **Several hobbies at once (#12).** «What shall we do?» takes a few hobbies (knitting under an audiobook): one clock runs for all of them, every apprentice works, and at the end their forms come one after another with the same time, each with its own mood, project and note.

### Fixed
- **The keyboard no longer covers the note (#15):** a field being typed in stays above the keyboard, also while a note grows line by line.
- **A chest no longer looks like a stuck task (#14):** a chest waiting to be opened has an «Open» button, and the hint says that all three tasks open it; it was what the red «1» on «Tasks» counted.
- **The timer opens at once:** after «Start timer» the clock page sometimes closed straight away, before the session was written.

<!-- tg
Можно включить несколько хобби сразу: вязание под аудиокнигу засчитается обоим
Клавиатура больше не закрывает заметку к занятию
Сундучок за все три задания теперь с кнопкой «Открыть» – это его ждала цифра на «Заданиях»
-->

## [1.3.1] - 2026-11-29

### Fixed
- **The village from Google Play sees this app:** Lingvale installed from Google Play is signed with Google's key, and the bridge answered only the one from GitHub, so its house stood with "signed differently". Now both are answered.

<!-- tg
Lingvale из Google Play теперь видит это приложение: раньше дом в деревне стоял с пометкой «собран другим ключом».
-->

## [1.3.0] - 2026-11-29

### Added
- **A home-screen widget (#11).** «This week's hobbies»: every apprentice with this week's minutes against its goal, in a list that scrolls; ▶ starts a session right there, ■ opens the app to write it down. It follows every change at once.
- **A 30-minute weekly goal (#10)** for a hobby there's little time for; goals like 90 minutes read «1,5 h».

<!-- tg
Появился виджет «Хобби недели»: минуты за неделю против цели и запуск занятия прямо с рабочего стола
Недельную цель можно поставить в 30 минут – для хобби, на которые времени совсем мало
-->

## [1.2.0] - 2026-11-27

- A hobby's records and a project's sessions show the date of each session, not just the time (#7).
- Own hobbies can have an icon of their own instead of the same gear: picked when the hobby is taken or later in its settings (#8).
- The button that finishes a project reads «Закончено!» and asks first; a finished project can go back to work, its progress as it was (#9).

<!-- tg
Новое: у своих хобби можно выбрать значок, чтобы они не были одинаковыми шестерёнками.
В записях о занятиях теперь видна дата.
Кнопка «Закончено!» сначала спрашивает, а готовый проект можно вернуть в работу.
-->

## [1.1.0] - 2026-11-25

- The tasks and challenges sheets can always be closed: a cross in the corner, and a strip of the screen above stays free to tap (#6).
- Project progress can be typed in exactly, fractions too (12.5%); the slider moves by one percent, not five (#2).
- A project can count stages instead of percent: 31 stages for a month's challenge, each ticked on its own (#4).
- Projects can wait in the plans: a kit or a pattern for later, started with one tap (#1).
- A hobby from the list can be taken more than once under its own name (English and Spanish), and embroidery is cross or satin stitch, with its own challenges (#3).
- The «practise before noon» task comes only on Saturdays and Sundays (#5).

<!-- tg
Новое: прогресс проекта можно ввести точно, с дробями, или разбить проект на этапы – например, 31 день челленджа.
Проекты можно отложить в планы: наборы и схемы на потом.
Можно взять несколько языков, а у вышивки появилась гладь со своими затеями.
Исправлено: меню заданий снова закрывается, а задание «до полудня» бывает только по выходным.
-->

## [1.0.1] - 2026-11-19

- The apprentices drawn in lavender and pink (the yoga sloth first of all) no longer show holes: the background is now cut out from the edges of each picture, not by colour.

<!-- tg
Исправлено: Асана, подмастерье йоги, и другие сиреневые и розовые питомцы больше не просвечивают насквозь.
-->

## [1.0.0] - 2026-11-19

First release.

- An attic workshop where every hobby has its own apprentice: 40 preset hobbies with their own creatures and 15 free apprentices for hobbies of your own.
- Sessions by timer (kept in the notification shade) or logged afterwards, with amounts, how it went, a photo, a note and a project.
- Ten ranks from hatchling to legend at ten thousand hours; a golden glow for the high ranks.
- A challenge of the day from every apprentice (160 in all), projects with progress and a showcase wall.
- The ledger: a year quilt, hours per hobby, when you practise, twelve weeks, streaks.
- Daily and weekly tasks with chests, sparks, a shop for the workshop, a shine elixir, more than eighty patches.
- Postcards as posts or stories. A backup file with photos. The Lingvale bridge. Russian and English.

<!-- tg
Knackling – подмастерья для твоих хобби. У вышивки, гитары, чтения и ещё 37 увлечений свой питомец, а для своего хобби можно взять одного из 15 свободных.
Подмастерье вылупляется на первом занятии и растёт с каждым часом практики – вплоть до звания Легенды на десяти тысячах часов.
Каждый день он предлагает затею, а ещё есть проекты, витрина работ, лоскутное одеяло года и открытки для соцсетей.
-->
