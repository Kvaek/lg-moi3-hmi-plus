"""Run the Java 8 feed and vector geometry checks without a vehicle SDK."""
from pathlib import Path
import subprocess
import tempfile
import unittest


class TachometerTest(unittest.TestCase):
    def test_oil_and_dial(self):
        tests = Path(__file__).resolve().parent
        overlay = tests.parent / 'overlay/performance'
        src = overlay / 'src/moi3/performance'
        cases = sorted((tests / 'tachometer').glob('*.java'))
        with tempfile.TemporaryDirectory() as work:
            subprocess.run(['javac', '--release', '8', '-encoding', 'UTF-8', '-d', work,
                            *(src / name for name in ('VehicleReadings.java', 'DisplayUnits.java',
                                                     'ThemeStyle.java', 'VectorDial.java')), *cases], check=True)
            for case in cases:
                with self.subTest(case=case.stem):
                    subprocess.run(['java', '-ea', '-cp', work, 'moi3.performance.' + case.stem,
                                    overlay / 'themes/hmi/theme.properties'], check=True)
