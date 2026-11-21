module.exports = {
  extends: ['stylelint-config-standard-scss'],
  rules: {
    'selector-id-pattern': null,
    'no-descending-specificity': null,
    'declaration-empty-line-before': null,
    'scss/dollar-variable-empty-line-after': null,
  },
  ignoreFiles: ['dist/**', 'node_modules/**'],
}
