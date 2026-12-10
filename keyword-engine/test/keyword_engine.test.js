'use strict';

const { extractKeywords } = require('../build/Release/keyword_engine');

test('ranks the most frequent word first', () => {
  expect(extractKeywords('java python java docker java python', 3)).toEqual(['java', 'python', 'docker']);
});

test('lowercases words and strips punctuation', () => {
  expect(extractKeywords('Docker, DOCKER. docker!', 5)).toEqual(['docker']);
});

test('drops stop words and very short words', () => {
  expect(extractKeywords('the and with go ai kubernetes', 5)).toEqual(['kubernetes']);
});

test('respects top_n', () => {
  expect(extractKeywords('alpha beta gamma delta', 2)).toHaveLength(2);
});
