/**
 * Idle Alchemist — Tester Feedback Form (round 2)
 *
 * Creates the Google Form in your own Google account.
 * How to run:
 *   1. Go to https://script.google.com and click "New project".
 *   2. Delete the sample code, paste this whole file, and click Save.
 *   3. Pick "createTesterForm" in the function dropdown and click Run.
 *   4. Allow the permissions Google asks for (it needs to create a form in your Drive).
 *   5. Open "Execution log" at the bottom: it prints the link to share and the link to edit.
 *
 * Each feature gets its own page with a rating scale (easy to compare between testers and
 * rounds) followed by one focused "how could we improve it?" question, so every answer points
 * at something specific to change.
 */
function createTesterForm() {
  var form = FormApp.create('Idle Alchemist — Tester Feedback (Round 2)');
  form.setDescription(
    'Thanks for testing Idle Alchemist again! This takes about 10 minutes.\n\n' +
    'WHAT WE CHANGED SINCE YOUR LAST FEEDBACK:\n' +
    '• The cauldron no longer shrinks when you finish a stage, unlock an achievement or use a potion.\n' +
    '• Stages are harder: they combine goals (hold sparks, buy upgrades, brew sparks, combos) with ' +
    'restrictions (tap limits, time limits, no apprentices, no potions) and a Retry button.\n' +
    '• Essence now has a use: the Shop has an Essence tab with permanent upgrades.\n' +
    '• 60 stages across two maps (Pinewoods and Frostpine Heights), with bosses every 10 stages and ' +
    'new upgrades that unlock along the way (Alembic, Ember Bellows, Transmutation Circle).\n' +
    '• Accounts with unique usernames, cloud saves, and a global leaderboard (with a private option).\n\n' +
    'WHAT WE WANT TO LEARN:\n' +
    'Each page asks about one part of the game. Please play at least 15 minutes and try to reach ' +
    'stage 10 before answering. Your answers decide what we build next.'
  );
  form.setProgressBar(true);
  form.setCollectEmail(false);
  form.setConfirmationMessage(
    'Thank you! We review every response and will share what we changed in the next build.'
  );

  // ---------- Page 1: About you ----------
  form.addSectionHeaderItem().setTitle('About you');
  form.addTextItem().setTitle('Name (optional)');
  form.addMultipleChoiceItem()
    .setTitle('Which version did you play?')
    .setChoiceValues(['Android app', 'Web browser', 'Desktop app'])
    .setRequired(true);
  form.addMultipleChoiceItem()
    .setTitle('How long did you play this build?')
    .setChoiceValues(['Under 10 minutes', '10–30 minutes', '30–60 minutes', 'Over an hour'])
    .setRequired(true);
  form.addScaleItem()
    .setTitle('How familiar are you with clicker / idle games?')
    .setBounds(1, 5).setLabels('Never played one', 'Play them a lot')
    .setRequired(true);

  // ---------- Page 2: Account & username ----------
  form.addPageBreakItem().setTitle('Creating your account')
    .setHelpText('The sign-up screen, choosing a username, and creating your first alchemist.');
  form.addScaleItem()
    .setTitle('How easy was it to create an account and sign in?')
    .setBounds(1, 5).setLabels('Very hard', 'Very easy').setRequired(true);
  form.addScaleItem()
    .setTitle('When choosing a username, was it clear whether the name was available?')
    .setBounds(1, 5).setLabels('Not clear at all', 'Very clear').setRequired(true);
  form.addParagraphTextItem()
    .setTitle('What was confusing or slow about getting started? What would you change?');

  // ---------- Page 3: Instructions & stage objectives ----------
  form.addPageBreakItem().setTitle('Instructions and stage goals')
    .setHelpText('The objective card at the top of each stage, its progress bars and restriction line.');
  form.addScaleItem()
    .setTitle('Were the instructions for each stage clear?')
    .setBounds(1, 5).setLabels('Never knew what to do', 'Always clear').setRequired(true);
  form.addScaleItem()
    .setTitle('Could you tell how close you were to finishing a stage from the progress bars?')
    .setBounds(1, 5).setLabels('Not at all', 'Easily').setRequired(true);
  form.addTextItem()
    .setTitle('Which stage number (if any) had instructions you did not understand?');
  form.addParagraphTextItem()
    .setTitle('How could we improve the instructions?');

  // ---------- Page 4: Core clicker gameplay ----------
  form.addPageBreakItem().setTitle('Core clicker gameplay')
    .setHelpText('Tapping the cauldron, the sparks counter, and buying Stronger Grip, Apprentice and Extra Hand.');
  form.addScaleItem()
    .setTitle('Was the core tapping gameplay easy to use?')
    .setBounds(1, 5).setLabels('Frustrating', 'Very easy').setRequired(true);
  form.addScaleItem()
    .setTitle('Did you understand what each upgrade does before buying it?')
    .setBounds(1, 5).setLabels('Not at all', 'Completely').setRequired(true);
  form.addMultipleChoiceItem()
    .setTitle('Did the cauldron ever change size or jump around (besides the small bounce when tapped)?')
    .setChoiceValues(['No, it stayed the same', 'Yes', "I didn't notice"]).setRequired(true);
  form.addParagraphTextItem()
    .setTitle('How can we improve the core gameplay?');

  // ---------- Page 5: Levels & challenges ----------
  form.addPageBreakItem().setTitle('Levels and challenges')
    .setHelpText('The Crucible Trail map, stage restrictions, bosses and the new upgrades in later stages.');
  form.addTextItem()
    .setTitle('What is the furthest stage you completed?')
    .setValidation(FormApp.createTextValidation()
      .setHelpText('Enter a number from 0 to 60.')
      .requireNumberBetween(0, 60).build())
    .setRequired(true);
  form.addScaleItem()
    .setTitle('How difficult were the stages overall?')
    .setBounds(1, 5).setLabels('Far too easy', 'Far too hard').setRequired(true);
  form.addScaleItem()
    .setTitle('Were the stages interesting enough to keep you playing?')
    .setBounds(1, 5).setLabels('Boring', 'Very interesting').setRequired(true);
  form.addGridItem()
    .setTitle('How did you feel about each type of challenge?')
    .setRows(['Tap limit', 'Time limit', 'No apprentices', 'No potions', 'Combo (taps within X seconds)', 'Boss stages'])
    .setColumns(['Fun', 'Okay', 'Frustrating', "Didn't see it"]);
  form.addMultipleChoiceItem()
    .setTitle('Did you use Retry after failing a stage?')
    .setChoiceValues(['Yes, and it worked well', 'Yes, but it was annoying', 'Never failed a stage', "Didn't notice it"]);
  form.addParagraphTextItem()
    .setTitle('Which stage did you get stuck on or quit, and why?');
  form.addParagraphTextItem()
    .setTitle('What else would you like to see in the levels (new goals, maps, upgrades, rewards)?');

  // ---------- Page 6: Essence shop ----------
  form.addPageBreakItem().setTitle('Essence and the Shop')
    .setHelpText('Essence is earned by clearing stages and spent on permanent upgrades in the Shop\'s Essence tab.');
  form.addScaleItem()
    .setTitle('Did you understand what Essence is and how to earn it?')
    .setBounds(1, 5).setLabels('No idea', 'Completely').setRequired(true);
  form.addScaleItem()
    .setTitle('Did the Essence upgrades feel worth buying?')
    .setBounds(1, 5).setLabels('Not worth it', 'Very worth it').setRequired(true);
  form.addCheckboxItem()
    .setTitle('Which Essence upgrades did you buy?')
    .setChoiceValues(['Stronger Hands', 'Head Start', 'Cheaper Upgrades', 'Swift Apprentices', "None — didn't find the Essence tab", 'None — chose not to']);
  form.addParagraphTextItem()
    .setTitle('How could we make Essence and the Shop better?');

  // ---------- Page 7: Achievements & leaderboard ----------
  form.addPageBreakItem().setTitle('Achievements and leaderboard')
    .setHelpText('The achievement pop-ups in stages, the Achievements screen, and the global Leaderboard tab.');
  form.addScaleItem()
    .setTitle('Did you notice the achievement pop-up when you unlocked one?')
    .setBounds(1, 5).setLabels('Never noticed', 'Always noticed');
  form.addScaleItem()
    .setTitle('Did the global leaderboard make you want to keep playing?')
    .setBounds(1, 5).setLabels('Not at all', 'A lot');
  form.addMultipleChoiceItem()
    .setTitle('Did you keep your stats private on the leaderboard?')
    .setChoiceValues(['No, I was visible', 'Yes, I went private', "Didn't know it was an option"]);
  form.addParagraphTextItem()
    .setTitle('What would make achievements or the leaderboard more motivating?');

  // ---------- Page 8: Bugs (with skip logic) ----------
  var bugsPage = form.addPageBreakItem().setTitle('Bugs');
  var hadBug = form.addMultipleChoiceItem()
    .setTitle('Did you run into any bugs, crashes or anything that looked broken?')
    .setRequired(true);

  var bugDetailsPage = form.addPageBreakItem().setTitle('Tell us about the bug')
    .setHelpText('One bug per answer is easiest for us. You can submit the form again for more.');
  form.addMultipleChoiceItem()
    .setTitle('How bad was it?')
    .setChoiceValues(['App crashed or froze', 'Blocked my progress', 'Annoying but I could keep playing', 'Cosmetic (looked wrong)'])
    .setRequired(true);
  form.addTextItem()
    .setTitle('Where did it happen? (screen and stage number)')
    .setRequired(true);
  form.addParagraphTextItem()
    .setTitle('What happened, and what did you expect to happen?')
    .setRequired(true);
  form.addParagraphTextItem()
    .setTitle('Steps to make it happen again (if you know them)');
  form.addTextItem()
    .setTitle('Link to a screenshot or video (optional)');

  // ---------- Page 9: Overall ----------
  var overallPage = form.addPageBreakItem().setTitle('Overall');
  form.addScaleItem()
    .setTitle('Overall, how much did you enjoy this build?')
    .setBounds(1, 10).setLabels('Not at all', 'Loved it').setRequired(true);
  form.addScaleItem()
    .setTitle('Compared to the last build you tested, is the game better?')
    .setBounds(1, 5).setLabels('Much worse', 'Much better');
  form.addMultipleChoiceItem()
    .setTitle('Which ONE area should we improve next?')
    .setChoiceValues(['Instructions / tutorial', 'Core tapping gameplay', 'Level difficulty and variety', 'Essence and the Shop', 'Achievements and leaderboard', 'Art, sound and feel', 'Performance and bugs'])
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

  Logger.log('Share this link with testers: ' + form.getPublishedUrl());
  Logger.log('Edit the form here: ' + form.getEditUrl());
}
