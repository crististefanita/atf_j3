import assert from 'node:assert/strict';
import {execFileSync} from 'node:child_process';

const profile = 'config/atf-native-test-matrix.json';

function edition(revision, expectedLanguage) {
    if (!/^(?:[a-f0-9]{40}|[a-f0-9]{64})$/u.test(revision)) {
        throw new Error('Use the full commit SHA for each published edition.');
    }
    const source = execFileSync('git', ['show', revision + ':' + profile], {encoding: 'utf8'});
    const {language, ...contract} = JSON.parse(source);
    assert.equal(language, expectedLanguage, revision + ' declares the wrong edition.');
    assert.ok(contract.guide && Object.keys(contract.modules ?? {}).length > 0, 'Declare the guide and module witnesses.');
    return contract;
}

const [english, romanian] = process.argv.slice(2);
assert.deepEqual(edition(english, 'en'), edition(romanian, 'ro'),
    'Keep the same guide and executable test witnesses in both editions.');
console.log('PARITY: both editions declare identical executable test witnesses.');
