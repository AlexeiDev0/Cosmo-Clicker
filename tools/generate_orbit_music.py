"""Render three original melodic game loops with only the Python standard library.

Run from the repository root: python tools/generate_orbit_music.py
"""

from array import array
import math
from pathlib import Path
import random
import wave

RATE = 22050
BPM = 112
BEAT = 60.0 / BPM
BARS = 16
DURATION = BARS * 4 * BEAT
OUT = Path(__file__).resolve().parents[1] / "app/src/main/res/raw"


def note(midi: int) -> float:
    return 440.0 * 2 ** ((midi - 69) / 12)


def add_tone(samples, start, duration, midi, level, voice):
    first = int(start * RATE)
    count = min(int(duration * RATE), len(samples) - first)
    if count <= 0:
        return
    freq = note(midi)
    attack = .012 if voice == "lead" else .025
    for i in range(count):
        t = i / RATE
        release = min(1.0, max(0.0, (duration - t) / min(.22, duration * .35)))
        envelope = min(1.0, t / attack) * release
        phase = 2 * math.pi * freq * t
        if voice == "lead":
            signal = math.sin(phase) * .75 + math.sin(phase * 2) * .17 + math.sin(phase * 3) * .08
            envelope *= math.exp(-t * 1.1)
        elif voice == "pad":
            signal = math.sin(phase) * .74 + math.sin(phase * 2) * .16 + math.sin(phase * 3) * .10
        else:
            signal = math.sin(phase) * .85 + math.sin(phase * 2) * .15
        samples[first + i] += level * envelope * signal


def add_kick(samples, start, level):
    first = int(start * RATE)
    for i in range(min(int(.28 * RATE), len(samples) - first)):
        t = i / RATE
        phase = 2 * math.pi * (55 * t + 65 * (1 - math.exp(-t * 25)) / 25)
        samples[first + i] += level * math.sin(phase) * math.exp(-t * 18)


def add_hat(samples, start, level, seed):
    rng = random.Random(seed)
    first = int(start * RATE)
    previous = 0.0
    for i in range(min(int(.09 * RATE), len(samples) - first)):
        t = i / RATE
        noise = rng.uniform(-1, 1)
        high = noise - previous * .8
        previous = noise
        samples[first + i] += level * high * math.exp(-t * 48)


def add_clap(samples, start, level, seed):
    rng = random.Random(seed)
    first = int(start * RATE)
    previous = 0.0
    for i in range(min(int(.17 * RATE), len(samples) - first)):
        t = i / RATE
        noise = rng.uniform(-1, 1)
        high = noise - previous * .65
        previous = noise
        samples[first + i] += level * high * math.exp(-t * 27)


def render(index, chords, melody):
    samples = array("f", [0.0]) * int(DURATION * RATE)
    for bar in range(BARS):
        start = bar * 4 * BEAT
        chord = chords[bar % len(chords)]
        for pitch in chord:
            add_tone(samples, start, 4 * BEAT - .03, pitch, .032, "pad")
        for beat in range(4):
            when = start + beat * BEAT
            add_tone(samples, when, BEAT * .72, chord[0] - 12, .09, "bass")
            add_kick(samples, when, .09 if beat in (0, 2) else .045)
            if beat in (1, 3):
                add_clap(samples, when, .022, index * 10000 + bar * 4 + beat)
            add_hat(samples, when, .015, index * 20000 + bar * 4 + beat)
            add_hat(samples, when + BEAT * .5, .012, index * 30000 + bar * 4 + beat)
        phrase = melody[bar % len(melody)]
        for step, pitch in enumerate(phrase):
            if pitch is not None:
                add_tone(samples, start + step * BEAT * .5, BEAT * (.38 if step % 2 else .65), pitch, .09, "lead")

    peak = max(abs(value) for value in samples)
    gain = min(.70 / peak, 3.0)
    pcm = array("h")
    for i, value in enumerate(samples):
        t = i / RATE
        fade = min(1.0, t / .7, (DURATION - t) / 1.0)
        pcm.append(int(max(-1.0, min(1.0, value * gain * fade)) * 32767))
    destination = OUT / f"music_orbit_melody_{index}.wav"
    with wave.open(str(destination), "wb") as file:
        file.setnchannels(1)
        file.setsampwidth(2)
        file.setframerate(RATE)
        file.writeframes(pcm.tobytes())
    print(destination, f"{DURATION:.1f}s", f"peak={peak:.3f}")


if __name__ == "__main__":
    render(1, [(48, 52, 55), (43, 47, 50), (45, 48, 52), (41, 45, 48)], [
        [72, None, 76, 79, 76, None, 74, 72],
        [71, None, 74, 79, 74, 71, None, 69],
        [69, 72, 76, None, 76, 72, 69, None],
        [69, None, 72, 76, 72, None, 69, 67],
    ])
    render(2, [(50, 54, 57), (45, 49, 52), (47, 50, 54), (43, 47, 50)], [
        [74, None, 78, 81, 78, 76, 74, None],
        [73, 76, None, 81, 76, None, 73, 71],
        [71, None, 74, 78, 81, 78, 74, None],
        [71, 74, 78, None, 74, 71, None, 69],
    ])
    render(3, [(53, 57, 60), (48, 52, 55), (50, 53, 57), (46, 50, 53)], [
        [77, None, 81, 84, 81, 77, 76, None],
        [76, 79, None, 84, 79, 76, None, 74],
        [74, None, 77, 81, 77, None, 74, 72],
        [72, 77, 81, None, 77, 74, 72, None],
    ])
