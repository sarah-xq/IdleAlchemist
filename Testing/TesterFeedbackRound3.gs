/*
 * Main coding: William Domingue-Fraser
 * AI-generated code: ~90%
 *
 * Builds the "Idle Alchemist -- Tester Feedback (Round 3)" Google Form in your own account, plus a
 * linked Google Sheet whose "Summary" tab shows averages and counts for the report.
 *
 * How to run:
 * 1. Go to https://script.google.com and click "New project".
 * 2. Delete the sample code, paste this whole file, and click Save.
 * 3. Pick "createTesterForm" in the function dropdown and click Run.
 * 4. Allow the permissions Google asks for (it creates a form and a sheet in your Drive).
 * 5. Open "Execution log" at the bottom: it prints the link to share, the edit link and the sheet link.
 *
 * Already created the form, but the run ended with "Table header row cell must have a value"?
 * Paste this updated file, pick "repairSummary" in the dropdown and click Run. It keeps your form
 * and its responses and rebuilds the Summary tab in the linked sheet.
 *
 * Changes from Round 2, following the teacher's feedback:
 * - Anonymous: no name question, no email collection, no Google sign-in required.
 * - Asks which device was used (emulator, older phone, newer phone...), not only the platform.
 * - A "Look, sound and feel" page, with "what was hard to use?" and "what wasn't fun?".
 * - Bugs are one open-ended answer (as many as they like) instead of one bug per response.
 * - Clear instructions on how far to play before answering.
 * - The linked sheet's Summary tab gives averages and counts to show in the report.
 */

/** Title of the form; repairSummary finds the form by it. */
var FORM_TITLE = 'Idle Alchemist -- Tester Feedback (Round 3)';

/** Name for the tab Google Forms writes responses into. */
var RESPONSES_SHEET = 'Form Responses 1';

function createTesterForm() {
  var form = FormApp.create(FORM_TITLE);
  form.setDescription(
      'Thanks for testing Idle Alchemist again! This takes about 10 to 15 minutes.\n\n' +
      'THIS FORM IS ANONYMOUS: it does not ask for your name, email or Google account.\n\n' +
      'BEFORE YOU ANSWER:\n' +
      'Please play for at least 20 minutes and clear at least stage 15. If you can, keep going to ' +
      'stage 30: beating its boss unlocks new Shop items we want your opinion on. Returning testers: ' +
      'your save carries over, so continue from where you stopped.\n\n' +
      'WHAT CHANGED SINCE ROUND 2 (you asked, we built it):\n' +
      '• More levels: one continuous trail of 150 stages across five regions (Pinewoods, Frostpine ' +
      'Heights, Emberdeep Caverns, Skyreach Spires, the Astral Sanctum). Just scroll; a banner names ' +
      'each region as you enter it.\n' +
      '• A tutorial wizard now points out where to tap in your first stage, on the trail and in the Shop.\n' +
      '• Simpler start: no separate "create an alchemist" step. Your alchemist is named after your ' +
      'username, and you can rename it from the trail card. Progress no longer disappears when the ' +
      'phone turns off.\n' +
      '• Fairer stages: the timer starts on your first tap or purchase, the goal card can be ' +
      'collapsed, end-of-stage pop-ups can no longer be skipped by accident, and "Continue" reopens ' +
      'a cleared stage.\n' +
      '• Potions carry over between stages and pause in "no potions" stages. Bought potions now go ' +
      'into a potion bag, so you drink them when you want.\n' +
      '• More upgrades: Essence upgrade limits rise each time you beat a region boss, and two new ' +
      'upgrades and two new potions unlock at stages 30 and 60 (look for the NEW badge on the Shop).\n' +
      '• Wizard wardrobe: hats, robes, staffs and relics bought with Essence, plus a one-time Royal ' +
      'Alchemist starter bundle with an exclusive crown. Payments are fake: no real money is charged.\n' +
      '• Sound: background music that gets more intense the more you tap (mute it from the ⋮ menu), ' +
      'and new pixel-art icons.\n' +
      '• Over 25 new achievements, and some now give free potions.'
  );
  form.setProgressBar(true);
  makeAnonymous(form);
  form.setConfirmationMessage(
      'Thank you! We read every response and will share what we changed in the next build.'
  );

  // ---------- Page 1: You and your setup ----------
  form.addSectionHeaderItem().setTitle('You and your setup')
      .setHelpText('Different devices can show different problems, so this helps us reproduce them.');
  form.addMultipleChoiceItem()
      .setTitle('Have you tested Idle Alchemist before?')
      .setChoiceValues(['No, this is my first time', 'Yes, one earlier round', 'Yes, both earlier rounds'])
      .setRequired(true);
  form.addMultipleChoiceItem()
      .setTitle('Which version did you play?')
      .setChoiceValues(['Android app', 'Web browser', 'Desktop app'])
      .setRequired(true);
  form.addMultipleChoiceItem()
      .setTitle('What device did you play on?')
      .setChoiceValues([
        'Android emulator',
        'Newer phone (about 3 years old or less)',
        'Older phone (more than 3 years old)',
        'Tablet',
        'Laptop or desktop computer',
      ])
      .showOtherOption(true)
      .setRequired(true);
  form.addTextItem()
      .setTitle('Device model or browser (optional)')
      .setHelpText('For example "Pixel 6", "Samsung A12" or "Chrome on Windows".');
  form.addMultipleChoiceItem()
      .setTitle('How long did you play this build?')
      .setChoiceValues(['Under 10 minutes', '10 to 20 minutes', '20 to 40 minutes', '40 to 60 minutes', 'Over an hour'])
      .setRequired(true);
  form.addTextItem()
      .setTitle('What is the furthest stage you completed?')
      .setHelpText('A number from 0 to 150. It is shown on the trail and in your Achievements.')
      .setValidation(FormApp.createTextValidation()
          .setHelpText('Enter a number from 0 to 150.')
          .requireNumberBetween(0, 150).build())
      .setRequired(true);
  form.addScaleItem()
      .setTitle('How familiar are you with clicker / idle games?')
      .setBounds(1, 5).setLabels('Never played one', 'Play them a lot')
      .setRequired(true);

  // ---------- Page 2: Getting started ----------
  form.addPageBreakItem().setTitle('Getting started')
      .setHelpText('Signing in, the tutorial wizard, and your first stages.');
  form.addScaleItem()
      .setTitle('How easy was it to sign up or sign in and start playing?')
      .setBounds(1, 5).setLabels('Very hard', 'Very easy').setRequired(true);
  form.addScaleItem()
      .setTitle('Did the tutorial wizard help you understand what to do?')
      .setBounds(1, 5).setLabels('Not at all', 'A lot').setRequired(true);
  form.addParagraphTextItem()
      .setTitle('What was confusing at the start, and what would have helped?');

  // ---------- Page 3: The trail and its stages ----------
  form.addPageBreakItem().setTitle('The trail and its stages')
      .setHelpText('The scrolling Crucible Trail, stage goals, restrictions and bosses.');
  form.addScaleItem()
      .setTitle('Were the goals for each stage clear?')
      .setBounds(1, 5).setLabels('Never knew what to do', 'Always clear').setRequired(true);
  form.addScaleItem()
      .setTitle('How difficult were the stages overall?')
      .setBounds(1, 5).setLabels('Far too easy', 'Far too hard').setRequired(true);
  form.addScaleItem()
      .setTitle('Were the stages interesting enough to keep you playing?')
      .setBounds(1, 5).setLabels('Boring', 'Very interesting').setRequired(true);
  form.addMultipleChoiceItem()
      .setTitle('Did you notice the region name appear when you scrolled into a new region?')
      .setChoiceValues(['Yes', 'No', "I didn't reach a new region"]);
  form.addGridItem()
      .setTitle('How did you feel about each type of challenge?')
      .setRows(['Tap limit', 'Time limit', 'No apprentices', 'No potions', 'Combo (taps within X seconds)', 'Boss stages'])
      .setColumns(['Fun', 'Okay', 'Frustrating', "Didn't see it"]);
  form.addParagraphTextItem()
      .setTitle('Which stage did you get stuck on or stop at, and why?');

  // ---------- Page 4: Upgrades, Essence and the Shop ----------
  form.addPageBreakItem().setTitle('Upgrades, Essence and the Shop')
      .setHelpText('Stage upgrades, permanent Essence upgrades, potions, the potion bag and the starter bundle.');
  form.addScaleItem()
      .setTitle('Did you understand what each upgrade does before buying it?')
      .setBounds(1, 5).setLabels('Not at all', 'Completely').setRequired(true);
  form.addScaleItem()
      .setTitle('Did the Essence upgrades feel worth buying?')
      .setBounds(1, 5).setLabels('Not worth it', 'Very worth it').setRequired(true);
  form.addCheckboxItem()
      .setTitle('Which Essence upgrades did you buy?')
      .setChoiceValues([
        'Stronger Hands', 'Head Start', 'Cheaper Upgrades', 'Swift Apprentices',
        'Master Alembics (after stage 30)', 'Essence Infusion (after stage 60)',
        "None -- didn't find the Essence tab", 'None -- chose not to',
      ]);
  form.addScaleItem()
      .setTitle('Was it clear that bought potions go into your potion bag until you drink them?')
      .setBounds(1, 5).setLabels('Not clear at all', 'Very clear');
  form.addMultipleChoiceItem()
      .setTitle('Did you notice the NEW badge when new Shop items unlocked?')
      .setChoiceValues(['Yes', 'No', "I didn't unlock anything new"]);
  form.addMultipleChoiceItem()
      .setTitle('What did you think of the Royal Alchemist starter bundle? (fake payment)')
      .setChoiceValues([
        'Bought it and it felt worth it',
        'Bought it but it was not worth it',
        "Saw it but didn't buy it",
        "Didn't see it",
      ]);
  form.addParagraphTextItem()
      .setTitle('How could we make upgrades, potions or the Shop better?');

  // ---------- Page 5: Wardrobe and achievements ----------
  form.addPageBreakItem().setTitle('Wardrobe and achievements')
      .setHelpText('Dressing your wizard, the Achievements screen and the global leaderboard.');
  form.addScaleItem()
      .setTitle('Was dressing up your wizard in the wardrobe fun?')
      .setBounds(1, 5).setLabels('Not fun', 'Very fun');
  form.addScaleItem()
      .setTitle('Did achievements and the leaderboard make you want to keep playing?')
      .setBounds(1, 5).setLabels('Not at all', 'A lot').setRequired(true);
  form.addMultipleChoiceItem()
      .setTitle('Did you notice that some achievements give free potions?')
      .setChoiceValues(['Yes, and I used them', "Yes, but I didn't use them", 'No']);
  form.addParagraphTextItem()
      .setTitle('What would make the wardrobe, achievements or leaderboard more motivating?');

  // ---------- Page 6: Look, sound and feel ----------
  form.addPageBreakItem().setTitle('Look, sound and feel')
      .setHelpText('How the game looks, sounds and feels to play.');
  form.addScaleItem()
      .setTitle('How much do you like the art style (pixel art, colours, the wizard)?')
      .setBounds(1, 5).setLabels('Dislike it', 'Love it').setRequired(true);
  form.addScaleItem()
      .setTitle('How much did you like the background music?')
      .setBounds(1, 5).setLabels('Dislike it', 'Love it');
  form.addMultipleChoiceItem()
      .setTitle('Did you mute the music?')
      .setChoiceValues(['No', 'Yes', "My sound was off, so I didn't hear it"]);
  form.addScaleItem()
      .setTitle('How satisfying did tapping and buying upgrades feel (animations, feedback)?')
      .setBounds(1, 5).setLabels('Not satisfying', 'Very satisfying').setRequired(true);
  form.addScaleItem()
      .setTitle('How easy was it to read text and tap buttons on your screen?')
      .setBounds(1, 5).setLabels('Very hard', 'Very easy').setRequired(true);
  form.addParagraphTextItem()
      .setTitle('Was anything hard to use? What and where?');
  form.addParagraphTextItem()
      .setTitle("Was anything not fun, boring or annoying? What would make it better?");

  // ---------- Page 7: Bugs (skips ahead when there were none) ----------
  form.addPageBreakItem().setTitle('Bugs');
  var hadBug = form.addMultipleChoiceItem()
      .setTitle('Did you run into any bugs, crashes or anything that looked broken?')
      .setRequired(true);
  var bugDetailsPage = form.addPageBreakItem().setTitle('Tell us about the bugs')
      .setHelpText('Describe as many as you like in one answer. You do not need to submit the form again.');
  form.addCheckboxItem()
      .setTitle('What kinds of problems did you hit? (pick all that apply)')
      .setChoiceValues([
        'App crashed or froze',
        'Lost progress or a purchase',
        'Blocked my progress',
        'Something was hard to reach or tap',
        'Looked wrong (layout, text, art)',
        'Sound or music problem',
      ])
      .showOtherOption(true)
      .setRequired(true);
  form.addParagraphTextItem()
      .setTitle('Describe what went wrong')
      .setHelpText('For each problem: what happened, where (screen and stage number), and what you expected. ' +
          'Steps to make it happen again help a lot.')
      .setRequired(true);
  form.addTextItem()
      .setTitle('Link to a screenshot or video (optional)');

  // ---------- Page 8: Overall ----------
  var overallPage = form.addPageBreakItem().setTitle('Overall');
  form.addScaleItem()
      .setTitle('Overall, how much did you enjoy this build?')
      .setBounds(1, 10).setLabels('Not at all', 'Loved it').setRequired(true);
  form.addScaleItem()
      .setTitle('Compared to the last build you tested, is the game better?')
      .setHelpText('Skip this if this is your first time testing.')
      .setBounds(1, 5).setLabels('Much worse', 'Much better');
  form.addScaleItem()
      .setTitle('How likely are you to keep playing after this test?')
      .setBounds(1, 5).setLabels('Not likely', 'Very likely').setRequired(true);
  form.addMultipleChoiceItem()
      .setTitle('Which ONE area should we improve next?')
      .setChoiceValues([
        'Tutorial and instructions', 'Core tapping gameplay', 'Level difficulty and variety',
        'Upgrades, potions and the Shop', 'Wardrobe, achievements and leaderboard',
        'Art, sound and feel', 'Performance and bugs',
      ])
      .showOtherOption(true)
      .setRequired(true);
  form.addParagraphTextItem()
      .setTitle('If you could change one thing about the game tomorrow, what would it be?');
  form.addParagraphTextItem()
      .setTitle('Anything else you want to tell us?');

  // Skip logic: "No" bugs jumps straight to the Overall page.
  hadBug.setChoices([
    hadBug.createChoice('Yes', bugDetailsPage),
    hadBug.createChoice('No', overallPage),
  ]);

  var spreadsheet = SpreadsheetApp.create('Idle Alchemist -- Round 3 Responses');
  form.setDestination(FormApp.DestinationType.SPREADSHEET, spreadsheet.getId());
  var sheet = buildSummary(form, spreadsheet.getId());

  Logger.log('Share this link with testers: ' + form.getPublishedUrl());
  Logger.log('Edit the form here: ' + form.getEditUrl());
  Logger.log('Responses and the Summary tab for the report: ' + sheet.getUrl());
}

/**
 * Turns off everything that could identify a tester: email collection, Google sign-in and the
 * one-response limit (which needs sign-in). Newer and older settings are both set, because Google
 * has changed which one the form honours; settings an account doesn't support are skipped.
 */
function makeAnonymous(form) {
  form.setCollectEmail(false);
  try { form.setEmailCollectionType(FormApp.EmailCollectionType.DO_NOT_COLLECT); } catch (e) { /* older API */ }
  try { form.setRequireLogin(false); } catch (e) { /* only Google Workspace accounts have this */ }
  form.setLimitOneResponsePerUser(false);
  form.setAllowResponseEdits(false);
}

/**
 * Rebuilds the Summary tab for a form already created by createTesterForm, keeping the form and
 * every response. Use it if that run ended with "Table header row cell must have a value".
 */
function repairSummary() {
  var files = DriveApp.getFilesByName(FORM_TITLE);
  var newest = null;
  while (files.hasNext()) {
    var file = files.next();
    if (file.getMimeType() === MimeType.GOOGLE_FORMS && (!newest || file.getDateCreated() > newest.getDateCreated())) {
      newest = file;
    }
  }
  if (!newest) throw new Error('No form called "' + FORM_TITLE + '" found in your Drive.');

  var form = FormApp.openById(newest.getId());
  var sheet = buildSummary(form, form.getDestinationId());
  Logger.log('Share this link with testers: ' + form.getPublishedUrl());
  Logger.log('Responses and the Summary tab for the report: ' + sheet.getUrl());
}

/**
 * Adds a "Summary" tab with averages for every rating question and counts for the setup
 * questions to the form's linked sheet. Formulas look columns up by question title, so they keep
 * working whatever order the columns end up in, and fill in as responses arrive.
 *
 * Google sets up the responses tab as a table, which can't hold anything else, so the summary
 * always goes in its own new tab.
 */
function buildSummary(form, spreadsheetId) {
  SpreadsheetApp.flush();
  var spreadsheet = SpreadsheetApp.openById(spreadsheetId);

  // The tab linked to the form: Google may have used the empty first tab for it.
  var responses = spreadsheet.getSheets().filter(function (tab) { return tab.getFormUrl(); })[0];
  if (responses) {
    if (responses.getName() === 'Summary') responses.setName(RESPONSES_SHEET);
    RESPONSES_SHEET = responses.getName();
  }

  // Start the Summary tab fresh, and drop any empty leftover tab (such as "Sheet1").
  spreadsheet.getSheets().forEach(function (tab) {
    var isResponses = responses && tab.getSheetId() === responses.getSheetId();
    if (!isResponses && (tab.getName() === 'Summary' || tab.getLastRow() === 0) && spreadsheet.getSheets().length > 1) {
      spreadsheet.deleteSheet(tab);
    }
  });
  var summary = spreadsheet.insertSheet('Summary', 0);
  var rows = [['Idle Alchemist -- Round 3 summary', '', '', ''], ['', '', '', '']];

  rows.push(['Total responses', '=MAX(0, COUNTA(INDIRECT("\'' + RESPONSES_SHEET + '\'!A:A")) - 1)', '', '']);
  rows.push(['', '', '', '']);

  // Rating and number questions: average, how many answered, lowest and highest.
  rows.push(['Rating question', 'Average', 'Answers', 'Range']);
  var numeric = form.getItems().filter(function (item) {
    return item.getType() === FormApp.ItemType.SCALE ||
        item.getTitle() === 'What is the furthest stage you completed?';
  });
  numeric.forEach(function (item) {
    var column = columnFor(item.getTitle());
    var scale = item.getType() === FormApp.ItemType.SCALE ? item.asScaleItem() : null;
    var title = item.getTitle() + (scale ? ' (' + scale.getLowerBound() + ' to ' + scale.getUpperBound() + ')' : '');
    rows.push([
      title,
      '=IFERROR(ROUND(AVERAGE(' + column + '), 2), "-")',
      '=IFERROR(COUNT(' + column + '), 0)',
      '=IFERROR(MIN(' + column + ') & " to " & MAX(' + column + '), "-")',
    ]);
  });

  // Single-choice setup questions: how many testers picked each answer.
  var counted = [
    'Have you tested Idle Alchemist before?',
    'Which version did you play?',
    'What device did you play on?',
    'How long did you play this build?',
    'Which ONE area should we improve next?',
  ];
  counted.forEach(function (questionTitle) {
    var item = form.getItems().filter(function (i) { return i.getTitle() === questionTitle; })[0];
    if (!item) return;
    rows.push(['', '', '', '']);
    rows.push([questionTitle, 'Testers', 'Share', '']);
    var column = columnFor(questionTitle);
    item.asMultipleChoiceItem().getChoices().forEach(function (choice) {
      var value = choice.getValue().replace(/"/g, '""');
      rows.push([
        '   ' + choice.getValue(),
        '=IFERROR(COUNTIF(' + column + ', "' + value + '"), 0)',
        '=IFERROR(COUNTIF(' + column + ', "' + value + '") / COUNTA(' + column + '), 0)',
        '',
      ]);
    });
  });

  summary.getRange(1, 1, rows.length, 4).setValues(rows);
  spreadsheet.setActiveSheet(summary);
  summary.getRange('A1').setFontWeight('bold').setFontSize(14);
  summary.getRange('A:A').setWrap(true);
  summary.setColumnWidth(1, 460);
  summary.setColumnWidths(2, 3, 110);
  rows.forEach(function (row, index) {
    if (row[1] === 'Average' || row[1] === 'Testers') {
      summary.getRange(index + 1, 1, 1, 4).setFontWeight('bold').setBackground('#efe6ff');
    }
    if (row[2] && String(row[2]).indexOf('COUNTA(') > 0) {
      summary.getRange(index + 1, 3).setNumberFormat('0%');
    }
  });
  return spreadsheet;
}

/**
 * The response column for the question titled [title], as a formula expression. Uses INDIRECT so
 * it still works if Google creates the responses tab after this script runs.
 */
function columnFor(title) {
  var escaped = title.replace(/"/g, '""');
  return 'INDEX(INDIRECT("\'' + RESPONSES_SHEET + '\'!A2:ZZ"), 0, MATCH("' + escaped + '", INDIRECT("\'' +
      RESPONSES_SHEET + '\'!1:1"), 0))';
}
