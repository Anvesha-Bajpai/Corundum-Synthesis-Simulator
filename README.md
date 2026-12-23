# Corundum-Synthesis-Simulator
Interactive Java Swing simulator modeling microwave heating, Arrhenius crystal yield, and optical color changes in doped corundum (ruby and sapphire) synthesis.

# Microwave-Assisted Doped Corundum Synthesis Simulator

A Java Swing desktop simulator exploring how microwave power, reaction time, dopant type, and dopant concentration affect heating, crystal yield, and visual appearance in doped corundum (such as ruby and sapphire).

## Features
- **Interactive Synthesis Controls:** Adjust dopant selection (Chromium for ruby, Iron/Titanium or Titanium for sapphire), microwave power (`200–1400 W`), reaction time (`30–600 s`), and dopant concentration (`0.05–3.00 wt%`).
- **Real-Time Simulation Loop:** Step-by-step numerical simulation (`dt = 1.0 s`) tracking peak temperature and crystal yield.
- **Live Graph (`ChartPanel`):** Plots temperature (°C) and yield (%) over time.
- **Crystal Preview (`CrystalPanel`):** Updates color hue, saturation, brightness, and opacity as parameters change.
- **Status Readout:** Flags high-purity synthesis, incomplete reaction/mixed phase, high concentration secondary-phase warnings, or overheating.

## Model & Assumptions
This is a simplified educational simulation rather than an exact laboratory model:
- **Thermal Balance:** Combines microwave energy absorption with radiative heat loss modeled via the Stefan–Boltzmann relation in a lumped heat-capacity step.
- **Crystal Growth:** Uses an Arrhenius-style temperature dependence above `800 K` alongside a first-order depletion factor `(1.0 - currentYield)`.
- **Simplifications:** Ignores spatial temperature gradients, exact phase diagrams, and detailed microwave-matter field distributions.

https://github.com/user-attachments/assets/c5867456-24e7-40b7-99b0-0659bdba6302

## How to Run
Requires Java (JDK 8 or newer):

```bash
javac Simulator.java
java Simulator


