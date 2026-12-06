import 'dart:math' as math;
import 'dart:ui' show ImageFilter;

import 'package:flutter/material.dart';
import 'package:flutter/physics.dart';
import 'package:flutter/scheduler.dart';
import 'package:flutter/services.dart';
import 'package:material_symbols_icons/symbols.dart';

import 'platform/assistant_bridge.dart';

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  SystemChrome.setSystemUIOverlayStyle(
    const SystemUiOverlayStyle(
      statusBarColor: Colors.transparent,
      statusBarIconBrightness: Brightness.light,
      systemNavigationBarColor: Color(0xFF0057E7),
      systemNavigationBarIconBrightness: Brightness.light,
    ),
  );
  runApp(const TouchAssistantApp());
}

/// True damped-harmonic-oscillator Curve backed by Flutter's SpringSimulation
/// so sheets, dialogs, and switches use genuine iOS spring physics with zero
/// manual AnimationController lifecycle issues.
class _SpringCurve extends Curve {
  _SpringCurve(
    SpringDescription spring, {
    double durationSeconds = 0.52,
  })  : _simulation = SpringSimulation(spring, 0.0, 1.0, 0.0),
        _durationSeconds = durationSeconds;

  final SpringSimulation _simulation;
  final double _durationSeconds;

  @override
  double transformInternal(double t) => _simulation.x(t * _durationSeconds);
}

/// Shared iOS SwiftUI-inspired spring constants and curves.
class IOSSpring {
  IOSSpring._();

  static const SpringDescription snappy = SpringDescription(
    mass: 1.0,
    stiffness: 460.0,
    damping: 27.0,
  );

  static const SpringDescription buoyant = SpringDescription(
    mass: 1.0,
    stiffness: 300.0,
    damping: 24.0,
  );

  static final Curve sheetCurve = _SpringCurve(
    const SpringDescription(mass: 1.0, stiffness: 300.0, damping: 22.0),
    durationSeconds: 0.58,
  );

  static final Curve dialogCurve = _SpringCurve(
    const SpringDescription(mass: 1.0, stiffness: 380.0, damping: 21.0),
    durationSeconds: 0.50,
  );

  static final Curve popCurve = _SpringCurve(
    const SpringDescription(mass: 1.0, stiffness: 460.0, damping: 21.0),
    durationSeconds: 0.46,
  );
}

/// Material 3 Expressive press-morphing button powered by SpringSimulation.
/// Smoothly interpolates corner radius, motion padding, width expansion/compression,
/// and spring scale—including sibling neighbor compression when inside a group.
class _M3MorphButton extends StatefulWidget {
  const _M3MorphButton({
    required this.onTap,
    required this.color,
    required this.restRadius,
    required this.pressedRadius,
    required this.child,
    this.restPadding = EdgeInsets.zero,
    this.pressedPadding = EdgeInsets.zero,
    this.width,
    this.height,
    this.pressedScale = 0.97,
    this.neighborSqueeze = 0.0,
    this.onPressChanged,
  });

  final VoidCallback onTap;
  final Color color;
  final BorderRadius restRadius;
  final BorderRadius pressedRadius;
  final EdgeInsets restPadding;
  final EdgeInsets pressedPadding;
  final double? width;
  final double? height;
  final double pressedScale;
  /// 0.0 at rest, >0.0 when an adjacent sibling button is pressed (compresses this button)
  final double neighborSqueeze;
  final ValueChanged<bool>? onPressChanged;
  final Widget child;

  @override
  State<_M3MorphButton> createState() => _M3MorphButtonState();
}

class _M3MorphButtonState extends State<_M3MorphButton>
    with TickerProviderStateMixin {
  // M3 Expressive Fast Spatial Spring (underdamped ~0.47 for crisp overshoot)
  static const SpringDescription _pressSpring = SpringDescription(
    mass: 1.0,
    stiffness: 720.0,
    damping: 25.0,
  );

  // M3 Expressive Default Spatial Spring for buoyant rebound overshoot
  static const SpringDescription _releaseSpring = SpringDescription(
    mass: 1.0,
    stiffness: 520.0,
    damping: 21.0,
  );

  late final AnimationController _pressController;
  late final AnimationController _squeezeController;

  @override
  void initState() {
    super.initState();
    _pressController = AnimationController.unbounded(vsync: this, value: 0.0);
    _squeezeController = AnimationController.unbounded(
      vsync: this,
      value: widget.neighborSqueeze,
    );
  }

  @override
  void didUpdateWidget(covariant _M3MorphButton oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (oldWidget.neighborSqueeze != widget.neighborSqueeze) {
      final sim = SpringSimulation(
        widget.neighborSqueeze > 0.5 ? _pressSpring : _releaseSpring,
        _squeezeController.value,
        widget.neighborSqueeze,
        _squeezeController.velocity,
      );
      _squeezeController.animateWith(sim);
    }
  }

  void _setPressed(bool pressed) {
    widget.onPressChanged?.call(pressed);
    final target = pressed ? 1.0 : 0.0;
    final sim = SpringSimulation(
      pressed ? _pressSpring : _releaseSpring,
      _pressController.value,
      target,
      _pressController.velocity,
    );
    _pressController.animateWith(sim);
  }

  double _lerpNonNeg(double a, double b, double t) =>
      (a + (b - a) * t).clamp(0.0, double.infinity);

  BorderRadius _morphRadius(double t, double sq) {
    // Pressing morphs toward pressedRadius; neighbor squeeze gently tightens corners too
    final effectiveT = t + sq * 0.35;
    return BorderRadius.only(
      topLeft: Radius.circular(
        _lerpNonNeg(widget.restRadius.topLeft.x, widget.pressedRadius.topLeft.x, effectiveT),
      ),
      topRight: Radius.circular(
        _lerpNonNeg(widget.restRadius.topRight.x, widget.pressedRadius.topRight.x, effectiveT),
      ),
      bottomLeft: Radius.circular(
        _lerpNonNeg(widget.restRadius.bottomLeft.x, widget.pressedRadius.bottomLeft.x, effectiveT),
      ),
      bottomRight: Radius.circular(
        _lerpNonNeg(widget.restRadius.bottomRight.x, widget.pressedRadius.bottomRight.x, effectiveT),
      ),
    );
  }

  EdgeInsets _morphPadding(double t, double sq) {
    final baseLeft = _lerpNonNeg(widget.restPadding.left, widget.pressedPadding.left, t);
    final baseRight = _lerpNonNeg(widget.restPadding.right, widget.pressedPadding.right, t);
    // Neighbor squeeze gently compresses horizontal padding
    final squeezePx = 4.0 * sq;
    return EdgeInsets.fromLTRB(
      (baseLeft - squeezePx).clamp(0.0, double.infinity),
      _lerpNonNeg(widget.restPadding.top, widget.pressedPadding.top, t),
      (baseRight - squeezePx).clamp(0.0, double.infinity),
      _lerpNonNeg(widget.restPadding.bottom, widget.pressedPadding.bottom, t),
    );
  }

  @override
  void dispose() {
    _pressController.dispose();
    _squeezeController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return Listener(
      behavior: HitTestBehavior.opaque,
      onPointerDown: (_) => _setPressed(true),
      onPointerUp: (_) => _setPressed(false),
      onPointerCancel: (_) => _setPressed(false),
      child: GestureDetector(
        behavior: HitTestBehavior.opaque,
        onTap: () {
          HapticFeedback.selectionClick();
          widget.onTap();
        },
        child: AnimatedBuilder(
          animation: Listenable.merge([_pressController, _squeezeController]),
          builder: (context, child) {
            final t = _pressController.value;
            final sq = _squeezeController.value;
            final scale = (1.0 - (1.0 - widget.pressedScale) * t).clamp(0.85, 1.06);
            final adjustedWidth = widget.width != null
                ? (widget.width! + (6.0 * t) - (6.0 * sq)).clamp(44.0, double.infinity)
                : null;

            return Transform.scale(
              scale: scale,
              child: Container(
                width: adjustedWidth,
                height: widget.height,
                decoration: BoxDecoration(
                  color: widget.color,
                  borderRadius: _morphRadius(t, sq),
                ),
                padding: _morphPadding(t, sq),
                child: child,
              ),
            );
          },
          child: widget.child,
        ),
      ),
    );
  }
}

/// M3 Expressive Connected Button Group: pressing one button expands its flex
/// weight with spatial spring overshoot while compressing its adjacent sibling(s).
class _M3ExpandedButtonGroup extends StatefulWidget {
  const _M3ExpandedButtonGroup({
    required this.itemCount,
    required this.gap,
    required this.itemBuilder,
    this.expandedRatio = 0.16,
  });

  final int itemCount;
  final double gap;
  final double expandedRatio;
  final Widget Function(
    BuildContext context,
    int index,
    double neighborSqueeze,
    ValueChanged<bool> onPressChanged,
  ) itemBuilder;

  @override
  State<_M3ExpandedButtonGroup> createState() => _M3ExpandedButtonGroupState();
}

class _M3ExpandedButtonGroupState extends State<_M3ExpandedButtonGroup>
    with SingleTickerProviderStateMixin {
  static const SpringDescription _groupSpring = SpringDescription(
    mass: 1.0,
    stiffness: 620.0,
    damping: 23.0,
  );

  late final AnimationController _controller;
  int? _activeIndex;

  @override
  void initState() {
    super.initState();
    _controller = AnimationController.unbounded(vsync: this, value: 0.0);
  }

  void _handlePress(int index, bool pressed) {
    if (pressed) {
      setState(() => _activeIndex = index);
      final sim = SpringSimulation(
        _groupSpring,
        _controller.value,
        1.0,
        _controller.velocity,
      );
      _controller.animateWith(sim);
    } else if (_activeIndex == index) {
      final sim = SpringSimulation(
        _groupSpring,
        _controller.value,
        0.0,
        _controller.velocity,
      );
      _controller.animateWith(sim);
    }
  }

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return AnimatedBuilder(
      animation: _controller,
      builder: (context, _) {
        final t = _controller.value;
        final active = _activeIndex;
        return Row(
          children: [
            for (int i = 0; i < widget.itemCount; i++) ...[
              if (i > 0) SizedBox(width: widget.gap),
              Builder(
                builder: (context) {
                  final isPressed = active == i;
                  final isAdjacent = active != null && (i - active).abs() == 1;
                  final adjacentCount = active == null
                      ? 1
                      : ((active > 0 ? 1 : 0) +
                          (active < widget.itemCount - 1 ? 1 : 0));
                  double weight = 1.0;
                  if (isPressed) {
                    weight = (1.0 + widget.expandedRatio * t).clamp(0.75, 1.35);
                  } else if (isAdjacent && adjacentCount > 0) {
                    weight =
                        (1.0 - (widget.expandedRatio / adjacentCount) * t)
                            .clamp(0.70, 1.25);
                  }
                  final flexInt = (weight * 1000).round().clamp(500, 1600);
                  return Expanded(
                    flex: flexInt,
                    child: widget.itemBuilder(
                      context,
                      i,
                      isAdjacent ? t.clamp(0.0, 1.2) : 0.0,
                      (pressed) => _handlePress(i, pressed),
                    ),
                  );
                },
              ),
            ],
          ],
        );
      },
    );
  }
}

/// Coordinates adjacent pill + circular icon button pairs (e.g. Save + Cancel,
/// Stop Assistant + Shortcuts) so pressing either button expands it and
/// squeezes its adjacent sibling with M3 Expressive spatial spring overshoot.
class _M3AdjacentPair extends StatefulWidget {
  const _M3AdjacentPair({
    required this.gap,
    required this.leftBuilder,
    required this.rightBuilder,
  });

  final double gap;
  final Widget Function(double squeeze, ValueChanged<bool> onPress) leftBuilder;
  final Widget Function(double squeeze, ValueChanged<bool> onPress) rightBuilder;

  @override
  State<_M3AdjacentPair> createState() => _M3AdjacentPairState();
}

class _M3AdjacentPairState extends State<_M3AdjacentPair> {
  bool _leftPressed = false;
  bool _rightPressed = false;

  @override
  Widget build(BuildContext context) {
    return Row(
      mainAxisSize: MainAxisSize.min,
      children: [
        widget.leftBuilder(
          _rightPressed ? 1.0 : 0.0,
          (p) {
            if (_leftPressed != p) setState(() => _leftPressed = p);
          },
        ),
        SizedBox(width: widget.gap),
        widget.rightBuilder(
          _leftPressed ? 1.0 : 0.0,
          (p) {
            if (_rightPressed != p) setState(() => _rightPressed = p);
          },
        ),
      ],
    );
  }
}

/// Fluid iOS-style spring press wrapper with velocity-preserving rebound,
/// subtle opacity highlight, and haptic feedback.
class _SpringPressable extends StatefulWidget {
  const _SpringPressable({
    required this.child,
    required this.onTap,
    this.pressedScale = 0.955,
  });

  final Widget child;
  final VoidCallback onTap;
  final double pressedScale;

  @override
  State<_SpringPressable> createState() => _SpringPressableState();
}

class _SpringPressableState extends State<_SpringPressable>
    with SingleTickerProviderStateMixin {
  late final AnimationController _controller;
  bool _pressed = false;

  @override
  void initState() {
    super.initState();
    _controller = AnimationController.unbounded(vsync: this, value: 1.0);
  }

  void _animateTo(double target) {
    final sim = SpringSimulation(
      IOSSpring.snappy,
      _controller.value,
      target,
      _controller.velocity,
    );
    _controller.animateWith(sim);
  }

  @override
  void dispose() {
    _controller.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      behavior: HitTestBehavior.opaque,
      onTapDown: (_) {
        if (!_pressed) setState(() => _pressed = true);
        _animateTo(widget.pressedScale);
      },
      onTapUp: (_) {
        if (_pressed) setState(() => _pressed = false);
        _animateTo(1.0);
        HapticFeedback.selectionClick();
        widget.onTap();
      },
      onTapCancel: () {
        if (_pressed) setState(() => _pressed = false);
        _animateTo(1.0);
      },
      child: AnimatedOpacity(
        opacity: _pressed ? 0.86 : 1.0,
        duration: const Duration(milliseconds: 90),
        curve: Curves.easeOut,
        child: AnimatedBuilder(
          animation: _controller,
          builder: (context, child) => Transform.scale(
            scale: _controller.value,
            child: child,
          ),
          child: widget.child,
        ),
      ),
    );
  }
}

/// Progressive Gaussian blur top bar (iOS-style) driven by scroll progress [0..1].
/// Zero GPU blur cost when [progress] == 0.
class _ProgressiveBlurTopBar extends StatelessWidget {
  const _ProgressiveBlurTopBar({
    required this.scrollProgress,
    required this.tintColor,
    required this.child,
    this.maxSigma = 18.0,
    this.topPadding = 0.0,
  });

  final ValueNotifier<double> scrollProgress;
  final Color tintColor;
  final Widget child;
  final double maxSigma;
  final double topPadding;

  @override
  Widget build(BuildContext context) {
    return ValueListenableBuilder<double>(
      valueListenable: scrollProgress,
      builder: (context, t, _) {
        final clamped = t.clamp(0.0, 1.0);
        final sigma = maxSigma * clamped;

        return Stack(
          children: [
            if (clamped > 0.005)
              Positioned.fill(
                child: ClipRect(
                  child: Stack(
                    children: [
                      // Soft progressive blur layer with feathered bottom edge
                      Positioned.fill(
                        child: ShaderMask(
                          shaderCallback: (rect) => const LinearGradient(
                            begin: Alignment.topCenter,
                            end: Alignment.bottomCenter,
                            colors: [
                              Colors.black,
                              Colors.black,
                              Colors.transparent,
                            ],
                            stops: [0.0, 0.72, 1.0],
                          ).createShader(rect),
                          blendMode: BlendMode.dstIn,
                          child: BackdropFilter(
                            filter: ImageFilter.blur(
                              sigmaX: sigma,
                              sigmaY: sigma,
                            ),
                            child: const SizedBox.expand(),
                          ),
                        ),
                      ),
                      // Smooth tonal gradient scrim blending into canvas
                      Positioned.fill(
                        child: DecoratedBox(
                          decoration: BoxDecoration(
                            gradient: LinearGradient(
                              begin: Alignment.topCenter,
                              end: Alignment.bottomCenter,
                              colors: [
                                tintColor.withValues(alpha: 0.72 * clamped),
                                tintColor.withValues(alpha: 0.36 * clamped),
                                tintColor.withValues(alpha: 0.0),
                              ],
                              stops: const [0.0, 0.68, 1.0],
                            ),
                          ),
                        ),
                      ),
                    ],
                  ),
                ),
              ),
            Padding(
              padding: EdgeInsets.only(top: topPadding),
              child: child,
            ),
          ],
        );
      },
    );
  }
}

/// Apple HIG iOS-style typographic hierarchy powered by the Allo variable font
/// (`wght` 100–900, `opsz` 9–32, `ROND` 0–100) + native Allo Unicode symbols.
class AlloText {
  AlloText._();

  static TextStyle _style(
    double size,
    double weight, {
    double roundness = 54,
    double ls = 0,
    double? height,
    Color? color,
    bool tabular = false,
  }) =>
      TextStyle(
        fontFamily: 'Allo',
        fontSize: size,
        letterSpacing: ls,
        height: height,
        color: color,
        fontFeatures: tabular ? const [FontFeature.tabularFigures()] : null,
        fontVariations: [
          FontVariation('wght', weight.clamp(100.0, 900.0)),
          FontVariation('opsz', size.clamp(9.0, 32.0)),
          FontVariation('ROND', roundness.clamp(0.0, 100.0)),
        ],
      );

  /// Largest Display Header — Organize condensed variable font (38pt, capitalized)
  static TextStyle largeTitle({Color? color}) => TextStyle(
        fontFamily: 'Organize',
        fontSize: 40,
        letterSpacing: 1.0,
        height: 1.06,
        color: color,
        fontVariations: const [FontVariation('wght', 800)],
      );

  /// Sheet Large App Bar Title — Organize condensed variable font (30pt, capitalized)
  static TextStyle sheetLargeTitle({Color? color}) => TextStyle(
        fontFamily: 'Organize',
        fontSize: 30,
        letterSpacing: 0.8,
        height: 1.08,
        color: color,
        fontVariations: const [FontVariation('wght', 800)],
      );

  /// iOS Title 2 — 22pt / 28pt leading
  static TextStyle title2({Color? color}) =>
      _style(22, 720, roundness: 74, ls: -0.26, height: 1.27, color: color);

  /// iOS Title 3 — 20pt / 25pt leading
  static TextStyle title3({Color? color}) =>
      _style(20, 660, roundness: 68, ls: -0.20, height: 1.25, color: color);

  /// iOS Headline — 17pt semibold / 22pt leading (nav titles, CTAs, dialogs)
  static TextStyle headline({Color? color}) =>
      _style(17, 620, roundness: 60, ls: -0.41, height: 1.29, color: color);

  /// iOS List Row Title — 17pt medium / 22pt leading (authentic iOS Settings row weight)
  static TextStyle listRow({Color? color}) =>
      _style(17, 520, roundness: 52, ls: -0.41, height: 1.29, color: color);

  /// iOS Body — 17pt regular / 22pt leading
  static TextStyle body({Color? color}) =>
      _style(17, 420, roundness: 44, ls: -0.41, height: 1.29, color: color);

  /// iOS Callout — 16pt / 21pt leading
  static TextStyle callout({Color? color, bool emphasized = false}) => _style(
        16,
        emphasized ? 620 : 450,
        roundness: emphasized ? 60 : 48,
        ls: -0.31,
        height: 1.31,
        color: color,
      );

  /// iOS Subheadline — 15pt / 20pt leading
  static TextStyle subheadline({Color? color, bool emphasized = false}) => _style(
        15,
        emphasized ? 620 : 460,
        roundness: emphasized ? 58 : 48,
        ls: -0.23,
        height: 1.33,
        color: color,
      );

  /// iOS Grouped Section Header — 13pt uppercase with subtle tracking & tabular numerals
  static TextStyle sectionHeader({Color? color}) => _style(
        13,
        560,
        roundness: 46,
        ls: 0.45,
        height: 1.30,
        color: color,
        tabular: true,
      );

  /// iOS Footnote — 13pt / 18pt leading (section sub-texts, row subtitles, footers)
  static TextStyle footnote({
    Color? color,
    bool emphasized = false,
    bool tabular = false,
  }) =>
      _style(
        13,
        emphasized ? 600 : 420,
        roundness: emphasized ? 54 : 44,
        ls: -0.08,
        height: 1.38,
        color: color,
        tabular: tabular,
      );

  /// iOS Caption 1 — 12pt / 16pt leading
  static TextStyle caption1({Color? color}) =>
      _style(12, 540, roundness: 50, ls: 0.0, height: 1.33, color: color);

  /// Native Allo Unicode symbol glyph
  static TextStyle symbol({
    double size = 17,
    double weight = 640,
    Color? color,
  }) =>
      _style(size, weight, roundness: 80, height: 1.0, color: color);

  /// Complete Material TextTheme mapped to the Apple HIG iOS type scale.
  static TextTheme textTheme(Brightness brightness) {
    final primary = brightness == Brightness.dark
        ? Colors.white
        : const Color(0xFF111827);
    final secondary = primary.withValues(alpha: 0.72);
    return TextTheme(
      displaySmall: largeTitle(color: primary),
      headlineSmall: title2(color: primary),
      titleLarge: title3(color: primary),
      titleMedium: headline(color: primary),
      titleSmall: subheadline(color: primary, emphasized: true),
      bodyLarge: body(color: primary),
      bodyMedium: subheadline(color: secondary),
      bodySmall: footnote(color: secondary),
      labelLarge: callout(color: primary, emphasized: true),
      labelMedium: caption1(color: secondary),
    );
  }
}

class AlloSymbol extends StatelessWidget {
  const AlloSymbol(
    this.glyph, {
    super.key,
    this.size = 17,
    this.weight = 650,
    this.color,
  });

  final String glyph;
  final double size;
  final double weight;
  final Color? color;

  @override
  Widget build(BuildContext context) {
    final resolvedColor = color ?? IconTheme.of(context).color ?? Colors.white;
    return Text(
      glyph,
      textAlign: TextAlign.center,
      style: AlloText.symbol(size: size, weight: weight, color: resolvedColor),
    );
  }
}

/// Material 3 Expressive 8-sided soft scallop / flower container shape.
class M3Scallop8Border extends OutlinedBorder {
  const M3Scallop8Border({super.side, this.lobeAmplitude = 0.062});

  final double lobeAmplitude;

  @override
  OutlinedBorder copyWith({BorderSide? side}) =>
      M3Scallop8Border(side: side ?? this.side, lobeAmplitude: lobeAmplitude);

  @override
  Path getOuterPath(Rect rect, {TextDirection? textDirection}) =>
      _buildScallopPath(rect, 0);

  @override
  Path getInnerPath(Rect rect, {TextDirection? textDirection}) =>
      _buildScallopPath(rect, side.width);

  Path _buildScallopPath(Rect rect, double inset) {
    final path = Path();
    final cx = rect.center.dx;
    final cy = rect.center.dy;
    final maxRx = math.max(1.0, rect.width / 2.0 - inset);
    final maxRy = math.max(1.0, rect.height / 2.0 - inset);
    final baseRx = maxRx / (1.0 + lobeAmplitude);
    final baseRy = maxRy / (1.0 + lobeAmplitude);
    const steps = 128;
    for (int i = 0; i <= steps; i++) {
      final theta = (2.0 * math.pi * i) / steps;
      final factor = 1.0 + lobeAmplitude * math.cos(8.0 * theta);
      final x = cx + baseRx * factor * math.cos(theta);
      final y = cy + baseRy * factor * math.sin(theta);
      if (i == 0) {
        path.moveTo(x, y);
      } else {
        path.lineTo(x, y);
      }
    }
    path.close();
    return path;
  }

  @override
  void paint(Canvas canvas, Rect rect, {TextDirection? textDirection}) {
    if (side.style == BorderStyle.none || side.width == 0) return;
    final paint = side.toPaint();
    canvas.drawPath(_buildScallopPath(rect, side.width / 2), paint);
  }

  @override
  ShapeBorder scale(double t) =>
      M3Scallop8Border(side: side.scale(t), lobeAmplitude: lobeAmplitude);
}

class _M3IconBadge extends StatelessWidget {
  const _M3IconBadge({
    this.icon,
    this.symbol,
    required this.backgroundColor,
    required this.iconColor,
    this.size = 42,
    this.symbolSize = 17,
    this.onTap,
  }) : assert(icon != null || symbol != null);

  final IconData? icon;
  final String? symbol;
  final Color backgroundColor;
  final Color iconColor;
  final double? size;
  final double symbolSize;
  final VoidCallback? onTap;

  @override
  Widget build(BuildContext context) {
    final content = Center(
      child: symbol != null
          ? AlloSymbol(
              symbol!,
              size: symbolSize,
              weight: 660,
              color: iconColor,
            )
          : Icon(
              icon,
              color: iconColor,
              size: symbolSize,
              weight: 560,
              opticalSize: symbolSize,
            ),
    );
    final material = Material(
      color: backgroundColor,
      shape: const M3Scallop8Border(),
      clipBehavior: Clip.antiAlias,
      child: content,
    );
    final badge = SizedBox(
      width: size ?? 42,
      height: size ?? 42,
      child: material,
    );
    if (onTap == null) return badge;
    return _SpringPressable(
      onTap: onTap!,
      pressedScale: 0.90,
      child: badge,
    );
  }
}

/// Cached static electric-blue canvas with subtle translucent wave/glow motifs.
/// Wrapped in RepaintBoundary so it is rasterized once and costs zero CPU during scroll/animation.
class _VibrantBackdrop extends StatelessWidget {
  const _VibrantBackdrop({required this.child});
  final Widget child;

  @override
  Widget build(BuildContext context) {
    return Stack(
      children: [
        const Positioned.fill(
          child: RepaintBoundary(
            child: Stack(
              children: [
                Positioned.fill(
                  child: DecoratedBox(
                    decoration: BoxDecoration(
                      gradient: LinearGradient(
                        begin: Alignment.topLeft,
                        end: Alignment.bottomRight,
                        colors: [
                          Color(0xFF0F92FF),
                          Color(0xFF0A74FF),
                          Color(0xFF0055E6),
                        ],
                        stops: [0.0, 0.52, 1.0],
                      ),
                    ),
                  ),
                ),
                Positioned.fill(
                  child: IgnorePointer(
                    child: CustomPaint(painter: _PlayfulRibbonPainter()),
                  ),
                ),
              ],
            ),
          ),
        ),
        child,
      ],
    );
  }
}

class _PlayfulRibbonPainter extends CustomPainter {
  const _PlayfulRibbonPainter();

  @override
  void paint(Canvas canvas, Size size) {
    final ribbonPaint = Paint()
      ..color = Colors.white.withValues(alpha: 0.075)
      ..style = PaintingStyle.stroke
      ..strokeWidth = size.width * 0.24
      ..strokeCap = StrokeCap.round
      ..strokeJoin = StrokeJoin.round;

    final path = Path()
      ..moveTo(-size.width * 0.12, size.height * 0.50)
      ..lineTo(size.width * 0.14, size.height * 0.30)
      ..lineTo(size.width * 0.36, size.height * 0.54)
      ..lineTo(size.width * 0.62, size.height * 0.34)
      ..lineTo(size.width * 0.86, size.height * 0.56)
      ..lineTo(size.width * 1.12, size.height * 0.38);
    canvas.drawPath(path, ribbonPaint);

    final glowPaint = Paint()
      ..shader = RadialGradient(
        center: const Alignment(0.0, -0.75),
        radius: 0.9,
        colors: [
          Colors.white.withValues(alpha: 0.16),
          Colors.transparent,
        ],
      ).createShader(Offset.zero & size);
    canvas.drawRect(Offset.zero & size, glowPaint);
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}

class _AssistantFunctionDef {
  const _AssistantFunctionDef({
    required this.id,
    required this.label,
    required this.subtitle,
    this.icon,
    this.symbol,
    required this.bg,
    required this.fg,
    required this.brightColor,
  }) : assert(icon != null || symbol != null);

  final String id;
  final String label;
  final String subtitle;
  final IconData? icon;
  final String? symbol;
  final Color bg;
  final Color fg;
  final Color brightColor;
}

const List<_AssistantFunctionDef> _allConfigurableFunctions = [
  _AssistantFunctionDef(
    id: 'torch',
    label: 'Flashlight',
    subtitle: 'Toggle camera torch on or off',
    icon: Symbols.flashlight_on_rounded,
    bg: Color(0xFFF3ECD2),
    fg: Color(0xFF3D3418),
    brightColor: Color(0xFFFFD60A),
  ),
  _AssistantFunctionDef(
    id: 'screen_off',
    label: 'Screen blackout',
    subtitle: 'Tap to black out OLED, long press to wake',
    icon: Symbols.dark_mode_rounded,
    bg: Color(0xFFD6E4FA),
    fg: Color(0xFF132D54),
    brightColor: Color(0xFF818CF8),
  ),
  _AssistantFunctionDef(
    id: 'screenshot',
    label: 'Screenshot',
    subtitle: 'Capture screen without overlay',
    icon: Symbols.screenshot_monitor_rounded,
    bg: Color(0xFFF0D9E8),
    fg: Color(0xFF462238),
    brightColor: Color(0xFFFF4D9E),
  ),
  _AssistantFunctionDef(
    id: 'lock',
    label: 'Lock screen',
    subtitle: 'Put your phone to sleep instantly',
    icon: Symbols.lock_rounded,
    bg: Color(0xFFDDD8F8),
    fg: Color(0xFF2A2256),
    brightColor: Color(0xFFC084FC),
  ),
  _AssistantFunctionDef(
    id: 'power',
    label: 'Power menu',
    subtitle: 'Open Android system power controls',
    icon: Symbols.power_settings_new_rounded,
    bg: Color(0xFFD2EAF8),
    fg: Color(0xFF12364C),
    brightColor: Color(0xFFFF5C5C),
  ),
  _AssistantFunctionDef(
    id: 'notifications',
    label: 'Notifications',
    subtitle: 'Pull down the notification shade',
    icon: Symbols.notifications_rounded,
    bg: Color(0xFFD5EDE2),
    fg: Color(0xFF173B2E),
    brightColor: Color(0xFF84CC16),
  ),
  _AssistantFunctionDef(
    id: 'back',
    label: 'Back',
    subtitle: 'Navigate back in any app',
    symbol: '←',
    bg: Color(0xFFF2DFD3),
    fg: Color(0xFF462818),
    brightColor: Color(0xFFFF9F0A),
  ),
  _AssistantFunctionDef(
    id: 'quick_settings',
    label: 'Quick settings',
    subtitle: 'Expand Android quick controls',
    icon: Symbols.tune_rounded,
    bg: Color(0xFFE7DBF5),
    fg: Color(0xFF331F4C),
    brightColor: Color(0xFF38BDF8),
  ),
  _AssistantFunctionDef(
    id: 'recents',
    label: 'Recent apps',
    subtitle: 'Open the app switcher',
    icon: Symbols.apps_rounded,
    bg: Color(0xFFD4E6FA),
    fg: Color(0xFF153359),
    brightColor: Color(0xFF2DD4BF),
  ),
  _AssistantFunctionDef(
    id: 'split_screen',
    label: 'Split screen',
    subtitle: 'Toggle split-screen multitasking',
    icon: Symbols.splitscreen_rounded,
    bg: Color(0xFFD2EEF2),
    fg: Color(0xFF0E3B42),
    brightColor: Color(0xFF22D3EE),
  ),
  _AssistantFunctionDef(
    id: 'all_apps',
    label: 'App drawer',
    subtitle: 'Open all installed apps',
    icon: Symbols.grid_view_rounded,
    bg: Color(0xFFF5EDD4),
    fg: Color(0xFF3F3412),
    brightColor: Color(0xFFFBBF24),
  ),
  _AssistantFunctionDef(
    id: 'accessibility_menu',
    label: 'Accessibility menu',
    subtitle: 'Trigger Android accessibility shortcut',
    icon: Symbols.accessibility_new_rounded,
    bg: Color(0xFFE6DCF6),
    fg: Color(0xFF311E50),
    brightColor: Color(0xFF60A5FA),
  ),
  _AssistantFunctionDef(
    id: 'dismiss_shade',
    label: 'Close shade',
    subtitle: 'Collapse notifications or quick settings',
    icon: Symbols.expand_less_rounded,
    bg: Color(0xFFD8EFE5),
    fg: Color(0xFF153A2B),
    brightColor: Color(0xFF34D399),
  ),
];

class TouchAssistantApp extends StatelessWidget {
  const TouchAssistantApp({super.key});

  @override
  Widget build(BuildContext context) {
    const seed = Color(0xFF0A74FF);
    return MaterialApp(
      debugShowCheckedModeBanner: false,
      title: 'Touch Assistant',
      theme: ThemeData(
        useMaterial3: true,
        fontFamily: 'Allo',
        textTheme: AlloText.textTheme(Brightness.light),
        colorScheme: ColorScheme.fromSeed(
          seedColor: seed,
          brightness: Brightness.light,
        ),
      ),
      darkTheme: ThemeData(
        useMaterial3: true,
        fontFamily: 'Allo',
        textTheme: AlloText.textTheme(Brightness.dark),
        colorScheme: ColorScheme.fromSeed(
          seedColor: seed,
          brightness: Brightness.dark,
        ),
      ),
      home: const AssistantHomePage(),
    );
  }
}

class AssistantHomePage extends StatefulWidget {
  const AssistantHomePage({super.key});

  @override
  State<AssistantHomePage> createState() => _AssistantHomePageState();
}

class _AssistantHomePageState extends State<AssistantHomePage>
    with WidgetsBindingObserver, TickerProviderStateMixin {
  final ScrollController _scrollController = ScrollController();
  final ValueNotifier<double> _topBlurProgress = ValueNotifier<double>(0.0);
  final ValueNotifier<bool> _marqueeActive = ValueNotifier<bool>(true);

  bool _accessibilityEnabled = false;
  bool _overlayGranted = false;
  bool _assistantRunning = false;
  bool _torchOn = false;
  bool _loading = true;
  bool _sheetOpen = false;
  bool _appResumed = true;
  bool _pendingStartAfterPermission = false;
  double _sheetCornerRadius = 40.0;
  List<String> _selectedRingActions = [
    'torch',
    'screenshot',
    'lock',
    'power',
    'notifications',
    'back',
  ];
  Map<String, dynamic> _assistantSettings = {
    'bubbleSize': 'medium',
    'idleOpacity': 0.92,
    'hubTheme': 'dark',
    'snapToEdge': true,
    'haptics': true,
    'autoDim': false,
  };

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
    _scrollController.addListener(_onMainScroll);
    _refreshStatus();
    _loadCustomActions();
    _loadAssistantSettings();
    _loadScreenCornerRadius();
  }

  Future<void> _loadAssistantSettings() async {
    try {
      final loaded = await AssistantBridge.getAssistantSettings();
      if (!mounted) return;
      setState(() => _assistantSettings = loaded);
    } catch (_) {}
  }

  Future<void> _loadScreenCornerRadius() async {
    try {
      final displayRadius = await AssistantBridge.getScreenCornerRadius();
      if (!mounted) return;
      // Concentric corner radius for an 8dp inset floating sheet
      final concentric = (displayRadius - 8.0).clamp(32.0, 56.0);
      setState(() => _sheetCornerRadius = concentric);
    } catch (_) {}
  }

  void _onMainScroll() {
    final offset = _scrollController.offset;
    final progress = (offset / 48.0).clamp(0.0, 1.0);
    if ((progress - _topBlurProgress.value).abs() > 0.005) {
      _topBlurProgress.value = progress;
    }
    _syncMarqueeActivity();
  }

  void _syncMarqueeActivity() {
    final visible = !_scrollController.hasClients || _scrollController.offset < 210.0;
    final shouldRun = _appResumed && !_sheetOpen && visible;
    if (_marqueeActive.value != shouldRun) {
      _marqueeActive.value = shouldRun;
    }
  }

  @override
  void dispose() {
    _scrollController.removeListener(_onMainScroll);
    _scrollController.dispose();
    _topBlurProgress.dispose();
    _marqueeActive.dispose();
    WidgetsBinding.instance.removeObserver(this);
    super.dispose();
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    _appResumed = state == AppLifecycleState.resumed;
    _syncMarqueeActivity();
    if (_appResumed) _refreshStatus();
  }

  Future<void> _loadCustomActions() async {
    try {
      final saved = await AssistantBridge.getAssistantActions();
      if (!mounted || saved.isEmpty) return;
      setState(() => _selectedRingActions = saved);
    } catch (_) {}
  }

  Future<void> _refreshStatus() async {
    try {
      final accessibility = await AssistantBridge.accessibilityEnabled;
      final overlay = await AssistantBridge.overlayPermissionGranted;
      var running = await AssistantBridge.isOverlayRunning;
      var autoStarted = false;

      if (_pendingStartAfterPermission) {
        if (accessibility && overlay && !running) {
          _pendingStartAfterPermission = false;
          running = await AssistantBridge.startFloatingAssistant();
          autoStarted = running;
        } else if (!accessibility && !overlay) {
          _pendingStartAfterPermission = false;
        }
      }

      if (!mounted) return;
      setState(() {
        _accessibilityEnabled = accessibility;
        _overlayGranted = overlay;
        _loading = false;
        _assistantRunning = running && accessibility && overlay;
      });
      if (autoStarted) {
        _showMessage('Floating assistant is running.', isSuccess: true);
      }
    } catch (_) {
      if (mounted) setState(() => _loading = false);
    }
  }

  Future<void> _openFeatureShortcutsSheet() async {
    _sheetOpen = true;
    _syncMarqueeActivity();

    final saved = await showModalBottomSheet<List<String>>(
      context: context,
      isScrollControlled: true,
      backgroundColor: Colors.transparent,
      barrierColor: Colors.black.withValues(alpha: 0.45),
      sheetAnimationStyle: AnimationStyle(
        duration: const Duration(milliseconds: 560),
        reverseDuration: const Duration(milliseconds: 280),
        curve: IOSSpring.sheetCurve,
        reverseCurve: Curves.easeInCubic,
      ),
      builder: (context) => _CustomizeAssistantSheet(
        initialSelection: _selectedRingActions,
        cornerRadius: _sheetCornerRadius,
      ),
    );

    _sheetOpen = false;
    _syncMarqueeActivity();

    if (saved != null && saved.isNotEmpty) {
      await AssistantBridge.setAssistantActions(saved);
      if (!mounted) return;
      setState(() => _selectedRingActions = saved);
      _showMessage(
        'Assistant shortcuts updated (${saved.length} actions).',
        isSuccess: true,
      );
    }
  }

  Future<void> _openAssistantSettingsSheet() async {
    _sheetOpen = true;
    _syncMarqueeActivity();

    final saved = await showModalBottomSheet<Map<String, dynamic>>(
      context: context,
      isScrollControlled: true,
      backgroundColor: Colors.transparent,
      barrierColor: Colors.black.withValues(alpha: 0.45),
      sheetAnimationStyle: AnimationStyle(
        duration: const Duration(milliseconds: 560),
        reverseDuration: const Duration(milliseconds: 280),
        curve: IOSSpring.sheetCurve,
        reverseCurve: Curves.easeInCubic,
      ),
      builder: (context) => _AssistantSettingsSheet(
        initialSettings: _assistantSettings,
        cornerRadius: _sheetCornerRadius,
      ),
    );

    _sheetOpen = false;
    _syncMarqueeActivity();

    if (saved != null) {
      await AssistantBridge.setAssistantSettings(saved);
      if (!mounted) return;
      setState(() => _assistantSettings = saved);
      _showMessage('Assistant settings saved.', isSuccess: true);
    } else {
      // Restore previous settings if the user cancelled after live preview
      await AssistantBridge.setAssistantSettings(_assistantSettings);
    }
  }

  Future<bool> _showAccessibilityDisclosure() async {
    _sheetOpen = true;
    _syncMarqueeActivity();
    final accepted = await showGeneralDialog<bool>(
      context: context,
      barrierDismissible: false,
      barrierLabel: 'Accessibility disclosure',
      barrierColor: Colors.black.withValues(alpha: 0.48),
      transitionDuration: const Duration(milliseconds: 480),
      pageBuilder: (context, _, __) {
        final colors = Theme.of(context).colorScheme;
        return Center(
          child: Padding(
            padding: const EdgeInsets.symmetric(horizontal: 24),
            child: Material(
              color: colors.surface,
              shape: RoundedRectangleBorder(
                borderRadius: BorderRadius.circular(28),
              ),
              elevation: 16,
              clipBehavior: Clip.antiAlias,
              child: Padding(
                padding: const EdgeInsets.fromLTRB(24, 24, 24, 20),
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    const _M3IconBadge(
                      icon: Symbols.accessibility_new_rounded,
                      backgroundColor: Color(0xFFF3ECD2),
                      iconColor: Color(0xFF3D3418),
                      size: 52,
                      symbolSize: 22,
                    ),
                    const SizedBox(height: 16),
                    Text(
                      'Why Touch Assistant needs Accessibility access',
                      style: AlloText.headline(color: colors.onSurface),
                      textAlign: TextAlign.center,
                    ),
                    const SizedBox(height: 10),
                    Text(
                      'Touch Assistant uses Android Accessibility actions only when you tap a shortcut. This lets it perform actions such as Home, Back, screenshot, lock screen, notifications and opening the power menu. The service does not read screen content, inspect app text, record accessibility events or send this information anywhere. You can turn the service off at any time in Android Settings.',
                      style: AlloText.footnote(color: colors.onSurfaceVariant),
                      textAlign: TextAlign.center,
                    ),
                    const SizedBox(height: 22),
                    _M3ExpandedButtonGroup(
                      itemCount: 2,
                      gap: 10,
                      expandedRatio: 0.16,
                      itemBuilder: (context, index, squeeze, onPressChanged) {
                        final isAgree = index == 1;
                        return _M3MorphButton(
                          onTap: () => Navigator.pop(context, isAgree),
                          onPressChanged: onPressChanged,
                          neighborSqueeze: squeeze,
                          color: isAgree
                              ? colors.primary
                              : colors.surfaceContainerHigh,
                          height: 56,
                          restRadius: BorderRadius.circular(28),
                          pressedRadius: BorderRadius.circular(12),
                          restPadding:
                              const EdgeInsets.symmetric(horizontal: 16),
                          pressedPadding:
                              const EdgeInsets.symmetric(horizontal: 20),
                          pressedScale: 0.97,
                          child: Center(
                            child: Text(
                              isAgree ? 'Agree' : 'Not now',
                              style: AlloText.footnote(
                                color: isAgree
                                    ? colors.onPrimary
                                    : colors.onSurface,
                                emphasized: true,
                              ),
                            ),
                          ),
                        );
                      },
                    ),
                  ],
                ),
              ),
            ),
          ),
        );
      },
      transitionBuilder: (context, animation, _, child) {
        final isForward = animation.status != AnimationStatus.reverse;
        final scaleAnim = CurvedAnimation(
          parent: animation,
          curve: IOSSpring.dialogCurve,
          reverseCurve: Curves.easeInCubic,
        );
        final fadeAnim = CurvedAnimation(
          parent: animation,
          curve: const Interval(0.0, 0.55, curve: Curves.easeOut),
          reverseCurve: Curves.easeIn,
        );
        final blurSigma = (6.0 * fadeAnim.value).clamp(0.0, 6.0);
        return Stack(
          children: [
            if (blurSigma > 0.1)
              Positioned.fill(
                child: BackdropFilter(
                  filter: ImageFilter.blur(
                    sigmaX: blurSigma,
                    sigmaY: blurSigma,
                  ),
                  child: const SizedBox.expand(),
                ),
              ),
            FadeTransition(
              opacity: fadeAnim,
              child: Transform.scale(
                scale: isForward
                    ? 0.88 + (0.12 * scaleAnim.value)
                    : 0.92 + (0.08 * scaleAnim.value),
                child: child,
              ),
            ),
          ],
        );
      },
    );
    _sheetOpen = false;
    _syncMarqueeActivity();
    return accepted ?? false;
  }

  Future<void> _enableAccessibility() async {
    final accepted = await _showAccessibilityDisclosure();
    if (accepted) await AssistantBridge.openAccessibilitySettings();
  }

  Future<void> _startAssistant() async {
    if (!_overlayGranted) {
      _pendingStartAfterPermission = true;
      await AssistantBridge.openOverlaySettings();
      return;
    }
    if (!_accessibilityEnabled) {
      _pendingStartAfterPermission = true;
      _showMessage('Enable Touch Assistant in Accessibility settings first.');
      await _enableAccessibility();
      return;
    }
    _pendingStartAfterPermission = false;
    final started = await AssistantBridge.startFloatingAssistant();
    if (!mounted) return;
    setState(() => _assistantRunning = started);
    _showMessage(
      started ? 'Floating assistant is running.' : 'Could not start the assistant.',
      isSuccess: started,
    );
  }

  Future<void> _stopAssistant() async {
    _pendingStartAfterPermission = false;
    await AssistantBridge.stopFloatingAssistant();
    if (mounted) setState(() => _assistantRunning = false);
  }

  Future<void> _runAction(String action, String label) async {
    try {
      final ok = action == 'torch'
          ? await AssistantBridge.toggleTorch()
          : await AssistantBridge.performAction(action);
      if (!mounted) return;
      if (action == 'torch' && ok) setState(() => _torchOn = !_torchOn);
      _showMessage(
        ok
            ? '$label triggered.'
            : (action == 'torch'
                ? 'Allow camera access, then tap Flashlight again.'
                : '$label is unavailable. Check permissions or Android version.'),
      );
    } on PlatformException catch (e) {
      _showMessage(e.message ?? 'Could not perform $label.');
    }
  }

  void _showMessage(String message, {bool isSuccess = false}) {
    ScaffoldMessenger.of(context)
      ..hideCurrentSnackBar()
      ..showSnackBar(
        SnackBar(
          behavior: SnackBarBehavior.floating,
          backgroundColor: const Color(0xFF101929),
          elevation: 10,
          duration: const Duration(milliseconds: 2200),
          margin: const EdgeInsets.fromLTRB(16, 0, 16, 16),
          padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 10),
          shape: StadiumBorder(
            side: BorderSide(
              color: Colors.white.withValues(alpha: 0.14),
              width: 1,
            ),
          ),
          content: Row(
            children: [
              _M3IconBadge(
                symbol: isSuccess ? '✓' : null,
                icon: isSuccess ? null : Symbols.info_rounded,
                backgroundColor: isSuccess
                    ? const Color(0xFFD5EDE2)
                    : const Color(0xFFD2EAF8),
                iconColor: isSuccess
                    ? const Color(0xFF173B2E)
                    : const Color(0xFF12364C),
                size: 28,
                symbolSize: 13,
              ),
              const SizedBox(width: 12),
              Expanded(
                child: Text(
                  message,
                  style: AlloText.footnote(
                    color: Colors.white,
                    emphasized: true,
                  ),
                ),
              ),
            ],
          ),
        ),
      );
  }

  List<_HeaderIconSpec> _buildHeaderIcons() => _allConfigurableFunctions
      .map(
        (fn) => _HeaderIconSpec(
          icon: fn.icon,
          symbol: fn.symbol,
          label: fn.id == 'torch' && _torchOn ? 'Flashlight • On' : fn.label,
          bg: fn.bg,
          fg: fn.fg,
        ),
      )
      .toList();

  @override
  Widget build(BuildContext context) {
    final headerIcons = _buildHeaderIcons();
    final topInset = MediaQuery.of(context).padding.top;

    return Scaffold(
      backgroundColor: const Color(0xFF0A74FF),
      body: _VibrantBackdrop(
        child: Stack(
          children: [
            RefreshIndicator(
              onRefresh: _refreshStatus,
              edgeOffset: topInset + 56,
              color: const Color(0xFF0A74FF),
              backgroundColor: Colors.white,
              child: CustomScrollView(
                controller: _scrollController,
                physics: const BouncingScrollPhysics(
                  parent: AlwaysScrollableScrollPhysics(),
                ),
                slivers: [
                  // Space for pinned progressive-blur top app bar (M3 Medium 56dp button)
                  SliverToBoxAdapter(
                    child: SizedBox(height: topInset + 74),
                  ),

                  // Battery-optimized auto-scrolling radial arc showcase
                  SliverToBoxAdapter(
                    child: Padding(
                      padding: const EdgeInsets.only(top: 10, bottom: 2),
                      child: _RadialArcIconMarquee(
                        items: headerIcons,
                        activeNotifier: _marqueeActive,
                      ),
                    ),
                  ),

                  // Centered editorial hero copy + spring-animated crisp white pill CTA
                  SliverToBoxAdapter(
                    child: Padding(
                      padding: const EdgeInsets.fromLTRB(28, 12, 28, 12),
                      child: Column(
                        children: [
                          Text(
                            _assistantRunning ? 'Active Now' : 'Welcome to',
                            style: AlloText.callout(
                              color: Colors.white.withValues(alpha: 0.82),
                            ),
                            textAlign: TextAlign.center,
                          ),
                          const SizedBox(height: 4),
                          Text(
                            'TOUCH ASSISTANT',
                            style: AlloText.largeTitle(color: Colors.white),
                            textAlign: TextAlign.center,
                          ),
                          const SizedBox(height: 12),
                          Text(
                            _assistantRunning
                                ? 'Your floating radial hub is active over every app. Tap Settings to customize your shortcuts.'
                                : 'Assign your favorite shortcut icons to a floating radial assistant—accessible over any app.',
                            style: AlloText.footnote(
                              color: Colors.white.withValues(alpha: 0.86),
                            ),
                            textAlign: TextAlign.center,
                          ),
                          const SizedBox(height: 28),
                          // M3 Expressive Medium Start/Stop pill (28->12dp radius + motion padding) + Feature Shortcuts icon button (28->16dp circle->squircle)
                          Row(
                            mainAxisSize: MainAxisSize.min,
                            children: [
                              _M3MorphButton(
                                onTap: _assistantRunning
                                    ? _stopAssistant
                                    : _startAssistant,
                                color: Colors.white,
                                height: 56,
                                restRadius: BorderRadius.circular(28),
                                pressedRadius: BorderRadius.circular(12),
                                restPadding:
                                    const EdgeInsets.symmetric(horizontal: 24),
                                pressedPadding:
                                    const EdgeInsets.symmetric(horizontal: 28),
                                pressedScale: 0.97,
                                child: Center(
                                  child: AnimatedSwitcher(
                                    duration:
                                        const Duration(milliseconds: 320),
                                    switchInCurve: IOSSpring.popCurve,
                                    switchOutCurve: Curves.easeIn,
                                    transitionBuilder: (child, anim) =>
                                        FadeTransition(
                                      opacity: anim,
                                      child: ScaleTransition(
                                        scale: Tween<double>(
                                          begin: 0.90,
                                          end: 1.0,
                                        ).animate(anim),
                                        child: child,
                                      ),
                                    ),
                                    child: Row(
                                      key: ValueKey<bool>(_assistantRunning),
                                      mainAxisSize: MainAxisSize.min,
                                      children: [
                                        AlloSymbol(
                                          _assistantRunning ? '■' : '▶',
                                          size: 17,
                                          color: const Color(0xFF1D36A8),
                                        ),
                                        const SizedBox(width: 8),
                                        Text(
                                          _assistantRunning
                                              ? 'Stop Assistant'
                                              : 'Start Assistant',
                                          style: AlloText.headline(
                                            color: const Color(0xFF1D36A8),
                                          ),
                                        ),
                                      ],
                                    ),
                                  ),
                                ),
                              ),
                              AnimatedSize(
                                duration: const Duration(milliseconds: 420),
                                curve: IOSSpring.popCurve,
                                alignment: Alignment.centerLeft,
                                child: AnimatedSwitcher(
                                  duration: const Duration(milliseconds: 380),
                                  switchInCurve: IOSSpring.popCurve,
                                  switchOutCurve: Curves.easeInCubic,
                                  transitionBuilder: (child, anim) =>
                                      FadeTransition(
                                    opacity: anim,
                                    child: ScaleTransition(
                                      scale: Tween<double>(
                                        begin: 0.45,
                                        end: 1.0,
                                      ).animate(anim),
                                      child: child,
                                    ),
                                  ),
                                  child: _assistantRunning
                                      ? Padding(
                                          key: const ValueKey<String>(
                                              'feature_btn'),
                                          padding:
                                              const EdgeInsets.only(left: 10),
                                          child: _M3MorphButton(
                                            onTap: _openFeatureShortcutsSheet,
                                            color: Colors.white
                                                .withValues(alpha: 0.22),
                                            width: 56,
                                            height: 56,
                                            restRadius:
                                                BorderRadius.circular(28),
                                            pressedRadius:
                                                BorderRadius.circular(16),
                                            pressedScale: 0.94,
                                            child: const Center(
                                              child: Icon(
                                                Symbols.tune_rounded,
                                                size: 22,
                                                weight: 560,
                                                color: Colors.white,
                                              ),
                                            ),
                                          ),
                                        )
                                      : const SizedBox.shrink(
                                          key: ValueKey<String>('feature_none'),
                                        ),
                                ),
                              ),
                            ],
                          ),
                        ],
                      ),
                    ),
                  ),

                  // Frosted iOS-style grouped setup list below the fold
                  SliverPadding(
                    padding: const EdgeInsets.fromLTRB(20, 28, 20, 48),
                    sliver: SliverList.list(children: [
                      Padding(
                        padding: const EdgeInsets.only(left: 14, bottom: 8),
                        child: Text(
                          'PERMISSIONS',
                          style: AlloText.sectionHeader(
                            color: Colors.white.withValues(alpha: 0.74),
                          ),
                        ),
                      ),
                      _PermissionTile(
                        icon: Symbols.accessibility_new_rounded,
                        badgeBg: const Color(0xFFF3ECD2),
                        badgeFg: const Color(0xFF3D3418),
                        title: 'Accessibility access',
                        subtitle:
                            'Screenshot, lock, Home, Back & system actions',
                        granted: _accessibilityEnabled,
                        loading: _loading,
                        borderRadius: const BorderRadius.vertical(
                          top: Radius.circular(24),
                          bottom: Radius.circular(6),
                        ),
                        onTap: _enableAccessibility,
                      ),
                      const SizedBox(height: 3),
                      _PermissionTile(
                        icon: Symbols.picture_in_picture_alt_rounded,
                        badgeBg: const Color(0xFFD5EDE2),
                        badgeFg: const Color(0xFF173B2E),
                        title: 'Display over other apps',
                        subtitle: 'Keep the radial assistant floating above apps',
                        granted: _overlayGranted,
                        loading: _loading,
                        borderRadius: const BorderRadius.vertical(
                          top: Radius.circular(6),
                          bottom: Radius.circular(24),
                        ),
                        onTap: () => AssistantBridge.openOverlaySettings(),
                      ),
                      const SizedBox(height: 10),
                      Padding(
                        padding: const EdgeInsets.symmetric(horizontal: 14),
                        child: Text(
                          'Power menu opens Android’s system power controls. Screenshots may be restricted by secure apps.',
                          style: AlloText.footnote(
                            color: Colors.white.withValues(alpha: 0.72),
                          ),
                          textAlign: TextAlign.left,
                        ),
                      ),
                    ]),
                  ),
                ],
              ),
            ),

            // Pinned top app bar with progressive blur while scrolling
            Positioned(
              top: 0,
              left: 0,
              right: 0,
              child: _ProgressiveBlurTopBar(
                scrollProgress: _topBlurProgress,
                tintColor: const Color(0xFF0E8CFF),
                topPadding: topInset,
                child: Padding(
                  padding: const EdgeInsets.fromLTRB(16, 8, 16, 12),
                  child: Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    crossAxisAlignment: CrossAxisAlignment.center,
                    children: [
                      // App logo matching the exact 56x56dp size & level of the Settings icon
                      Container(
                        width: 56,
                        height: 56,
                        decoration: BoxDecoration(
                          shape: BoxShape.circle,
                          border: Border.all(
                            color: Colors.white.withValues(alpha: 0.28),
                            width: 1,
                          ),
                        ),
                        child: ClipOval(
                          child: Image.asset(
                            'assets/images/app_logo.png',
                            fit: BoxFit.cover,
                            filterQuality: FilterQuality.high,
                          ),
                        ),
                      ),
                      // M3 Expressive Medium IconButton (56x56dp, 28->16dp circle-to-square morph)
                      _M3MorphButton(
                        onTap: _openAssistantSettingsSheet,
                        color: Colors.white.withValues(alpha: 0.18),
                        width: 56,
                        height: 56,
                        restRadius: BorderRadius.circular(28),
                        pressedRadius: BorderRadius.circular(16),
                        pressedScale: 0.94,
                        child: const Center(
                          child: AlloSymbol(
                            '⌘',
                            size: 22,
                            color: Colors.white,
                          ),
                        ),
                      ),
                    ],
                  ),
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}

/// Customize Assistant sheet with its own progressive-blur top bar while scrolling.
class _CustomizeAssistantSheet extends StatefulWidget {
  const _CustomizeAssistantSheet({
    required this.initialSelection,
    required this.cornerRadius,
  });
  final List<String> initialSelection;
  final double cornerRadius;

  @override
  State<_CustomizeAssistantSheet> createState() =>
      _CustomizeAssistantSheetState();
}

class _CustomizeAssistantSheetState extends State<_CustomizeAssistantSheet> {
  final ScrollController _sheetScroll = ScrollController();
  final ValueNotifier<double> _sheetBlurProgress = ValueNotifier<double>(0.0);
  late final List<String> _draft;

  @override
  void initState() {
    super.initState();
    _draft = List<String>.from(widget.initialSelection);
    _sheetScroll.addListener(_onSheetScroll);
  }

  void _onSheetScroll() {
    final progress = (_sheetScroll.offset / 36.0).clamp(0.0, 1.0);
    if ((progress - _sheetBlurProgress.value).abs() > 0.005) {
      _sheetBlurProgress.value = progress;
    }
  }

  @override
  void dispose() {
    _sheetScroll.removeListener(_onSheetScroll);
    _sheetScroll.dispose();
    _sheetBlurProgress.dispose();
    super.dispose();
  }

  Widget _buildShortcutRow({
    required _AssistantFunctionDef fn,
    required bool selected,
    required bool isFirst,
    required bool isLast,
    required VoidCallback onTap,
  }) {
    final restRadius = BorderRadius.vertical(
      top: Radius.circular(isFirst ? 24 : 6),
      bottom: Radius.circular(isLast ? 24 : 6),
    );
    final pressedRadius = BorderRadius.vertical(
      top: Radius.circular(isFirst ? 14 : 10),
      bottom: Radius.circular(isLast ? 14 : 10),
    );
    return _M3MorphButton(
      onTap: onTap,
      color: selected
          ? Colors.white.withValues(alpha: 0.14)
          : Colors.white.withValues(alpha: 0.06),
      restRadius: restRadius,
      pressedRadius: pressedRadius,
      restPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 13),
      pressedPadding: const EdgeInsets.symmetric(horizontal: 19, vertical: 13),
      pressedScale: 0.985,
      child: Row(
          children: [
            SizedBox(
              width: 24,
              child: Center(
                child: fn.symbol != null
                    ? AlloSymbol(
                        fn.symbol!,
                        size: 17,
                        weight: 660,
                        color: fn.brightColor,
                      )
                    : Icon(
                        fn.icon,
                        size: 20,
                        weight: 560,
                        opticalSize: 20,
                        color: fn.brightColor,
                      ),
              ),
            ),
            const SizedBox(width: 14),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    fn.label,
                    style: AlloText.listRow(color: Colors.white),
                  ),
                  Text(
                    fn.subtitle,
                    style: AlloText.footnote(
                      color: Colors.white.withValues(alpha: 0.62),
                    ),
                  ),
                ],
              ),
            ),
            const SizedBox(width: 8),
            AnimatedSwitcher(
              duration: const Duration(milliseconds: 280),
              switchInCurve: IOSSpring.popCurve,
              transitionBuilder: (child, anim) => ScaleTransition(
                scale: anim,
                child: FadeTransition(opacity: anim, child: child),
              ),
              child: AlloSymbol(
                selected ? '✓' : '+',
                key: ValueKey<bool>(selected),
                size: 17,
                color: selected
                    ? const Color(0xFFD5EDE2)
                    : Colors.white.withValues(alpha: 0.55),
              ),
            ),
          ],
        ),
      );
  }

  Widget _buildSystemSettingRow({
    required IconData icon,
    required Color bg,
    required Color fg,
    required String title,
    required String subtitle,
    required bool isFirst,
    required bool isLast,
    required VoidCallback onTap,
  }) {
    final restRadius = BorderRadius.vertical(
      top: Radius.circular(isFirst ? 24 : 6),
      bottom: Radius.circular(isLast ? 24 : 6),
    );
    final pressedRadius = BorderRadius.vertical(
      top: Radius.circular(isFirst ? 14 : 10),
      bottom: Radius.circular(isLast ? 14 : 10),
    );
    return _M3MorphButton(
      onTap: onTap,
      color: Colors.white.withValues(alpha: 0.06),
      restRadius: restRadius,
      pressedRadius: pressedRadius,
      restPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 13),
      pressedPadding: const EdgeInsets.symmetric(horizontal: 19, vertical: 13),
      pressedScale: 0.985,
      child: Row(
          children: [
            SizedBox(
              width: 24,
              child: Center(
                child: Icon(
                  icon,
                  size: 17,
                  weight: 560,
                  opticalSize: 17,
                  color: bg,
                ),
              ),
            ),
            const SizedBox(width: 14),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(title, style: AlloText.listRow(color: Colors.white)),
                  Text(
                    subtitle,
                    style: AlloText.footnote(
                      color: Colors.white.withValues(alpha: 0.62),
                    ),
                  ),
                ],
              ),
            ),
            const SizedBox(width: 8),
            AlloSymbol(
              '›',
              size: 17,
              color: Colors.white.withValues(alpha: 0.60),
            ),
          ],
        ),
      );
  }

  @override
  Widget build(BuildContext context) {
    final sheetHeight = MediaQuery.of(context).size.height * 0.80;
    final activeItems = _draft
        .map(
          (id) => _allConfigurableFunctions.firstWhere(
            (fn) => fn.id == id,
            orElse: () => _allConfigurableFunctions.first,
          ),
        )
        .toList();
    final inactiveItems = _allConfigurableFunctions
        .where((fn) => !_draft.contains(fn.id))
        .toList();

    return Padding(
      padding: const EdgeInsets.fromLTRB(8, 0, 8, 8),
      child: ClipRRect(
        borderRadius: BorderRadius.circular(widget.cornerRadius),
        child: Material(
          color: const Color(0xFF101929),
          child: SizedBox(
            height: sheetHeight,
            child: Stack(
              children: [
                ListView(
                  controller: _sheetScroll,
                  physics: const BouncingScrollPhysics(
                    parent: AlwaysScrollableScrollPhysics(),
                  ),
                  padding: const EdgeInsets.fromLTRB(20, 118, 20, 32),
                  children: [
                    // Section 1: iOS-style grouped ACTIVE header with right-aligned tabular count
                    Padding(
                      padding: const EdgeInsets.fromLTRB(14, 4, 14, 8),
                      child: Row(
                        children: [
                          Text(
                            'ACTIVE',
                            style: AlloText.sectionHeader(
                              color: Colors.white.withValues(alpha: 0.60),
                            ),
                          ),
                          const Spacer(),
                          Text(
                            '${activeItems.length}/6',
                            style: AlloText.sectionHeader(
                              color: Colors.white.withValues(alpha: 0.60),
                            ),
                          ),
                        ],
                      ),
                    ),
                    for (int i = 0; i < activeItems.length; i++) ...[
                      if (i > 0) const SizedBox(height: 3),
                      _buildShortcutRow(
                        fn: activeItems[i],
                        selected: true,
                        isFirst: i == 0,
                        isLast: i == activeItems.length - 1,
                        onTap: () {
                          if (_draft.length > 1) {
                            setState(() => _draft.remove(activeItems[i].id));
                          }
                        },
                      ),
                    ],
                    Padding(
                      padding: const EdgeInsets.fromLTRB(14, 8, 14, 0),
                      child: Text(
                        'Home stays pinned in the center of the radial assistant.',
                        style: AlloText.footnote(
                          color: Colors.white.withValues(alpha: 0.56),
                        ),
                      ),
                    ),

                    // Section 2: iOS-style grouped NOT ACTIVE header
                    if (inactiveItems.isNotEmpty) ...[
                      const SizedBox(height: 24),
                      Padding(
                        padding: const EdgeInsets.fromLTRB(14, 0, 14, 8),
                        child: Text(
                          'NOT ACTIVE',
                          style: AlloText.sectionHeader(
                            color: Colors.white.withValues(alpha: 0.60),
                          ),
                        ),
                      ),
                      for (int i = 0; i < inactiveItems.length; i++) ...[
                        if (i > 0) const SizedBox(height: 3),
                        _buildShortcutRow(
                          fn: inactiveItems[i],
                          selected: false,
                          isFirst: i == 0,
                          isLast: i == inactiveItems.length - 1,
                          onTap: () {
                            if (_draft.length < 6) {
                              setState(() => _draft.add(inactiveItems[i].id));
                            } else {
                              HapticFeedback.heavyImpact();
                            }
                          },
                        ),
                      ],
                    ],

                    // Section 3: iOS-style ACCESSIBILITY SETTINGS
                    const SizedBox(height: 24),
                    Padding(
                      padding: const EdgeInsets.fromLTRB(14, 0, 14, 8),
                      child: Text(
                        'ACCESSIBILITY SETTINGS',
                        style: AlloText.sectionHeader(
                          color: Colors.white.withValues(alpha: 0.60),
                        ),
                      ),
                    ),
                    _buildSystemSettingRow(
                      icon: Symbols.accessibility_new_rounded,
                      bg: const Color(0xFFFFD60A),
                      fg: const Color(0xFF3D3418),
                      title: 'Android Accessibility',
                      subtitle: 'Services, timing, and interaction controls',
                      isFirst: true,
                      isLast: false,
                      onTap: () => AssistantBridge.openAccessibilitySettings(),
                    ),
                    const SizedBox(height: 3),
                    _buildSystemSettingRow(
                      icon: Symbols.closed_caption_rounded,
                      bg: const Color(0xFFC084FC),
                      fg: const Color(0xFF2A2256),
                      title: 'Captions & audio',
                      subtitle: 'Live captions and subtitle preferences',
                      isFirst: false,
                      isLast: false,
                      onTap: () => AssistantBridge.openSystemSettings('captions'),
                    ),
                    const SizedBox(height: 3),
                    _buildSystemSettingRow(
                      icon: Symbols.text_fields_rounded,
                      bg: const Color(0xFF38BDF8),
                      fg: const Color(0xFF12364C),
                      title: 'Display & text size',
                      subtitle: 'Font scaling, brightness, and screen options',
                      isFirst: false,
                      isLast: false,
                      onTap: () => AssistantBridge.openSystemSettings('display'),
                    ),
                    const SizedBox(height: 3),
                    _buildSystemSettingRow(
                      icon: Symbols.volume_up_rounded,
                      bg: const Color(0xFFFF4D9E),
                      fg: const Color(0xFF462238),
                      title: 'Sound & vibration',
                      subtitle: 'Haptics, ring, and media audio levels',
                      isFirst: false,
                      isLast: false,
                      onTap: () => AssistantBridge.openSystemSettings('sound'),
                    ),
                    const SizedBox(height: 3),
                    _buildSystemSettingRow(
                      icon: Symbols.picture_in_picture_alt_rounded,
                      bg: const Color(0xFF34D399),
                      fg: const Color(0xFF173B2E),
                      title: 'Display over other apps',
                      subtitle: 'Floating overlay permission for Touch Assistant',
                      isFirst: false,
                      isLast: true,
                      onTap: () => AssistantBridge.openOverlaySettings(),
                    ),
                    Padding(
                      padding: const EdgeInsets.fromLTRB(14, 8, 14, 0),
                      child: Text(
                        'Opens Android system settings for accessibility, captions, display, and audio controls.',
                        style: AlloText.footnote(
                          color: Colors.white.withValues(alpha: 0.56),
                        ),
                      ),
                    ),
                  ],
                ),

                // Pinned iOS-style Large App Bar with progressive blur + Medium Cancel & Save buttons
                Positioned(
                  top: 0,
                  left: 0,
                  right: 0,
                  child: _ProgressiveBlurTopBar(
                    scrollProgress: _sheetBlurProgress,
                    tintColor: const Color(0xFF101929),
                    child: Padding(
                      padding: const EdgeInsets.fromLTRB(20, 10, 16, 16),
                      child: Column(
                        children: [
                          Container(
                            width: 36,
                            height: 4,
                            margin: const EdgeInsets.only(bottom: 12),
                            decoration: BoxDecoration(
                              color: Colors.white.withValues(alpha: 0.28),
                              borderRadius: BorderRadius.circular(999),
                            ),
                          ),
                          Row(
                            crossAxisAlignment: CrossAxisAlignment.center,
                            children: [
                              Expanded(
                                child: Column(
                                  crossAxisAlignment: CrossAxisAlignment.start,
                                  mainAxisSize: MainAxisSize.min,
                                  children: [
                                    Text(
                                      'CUSTOMIZE',
                                      style: AlloText.sheetLargeTitle(
                                        color: Colors.white,
                                      ),
                                      maxLines: 1,
                                      overflow: TextOverflow.ellipsis,
                                    ),
                                    const SizedBox(height: 2),
                                    Text(
                                      '${_draft.length}/6 active shortcuts',
                                      style: AlloText.footnote(
                                        color: Colors.white
                                            .withValues(alpha: 0.62),
                                        tabular: true,
                                      ),
                                      maxLines: 1,
                                      overflow: TextOverflow.ellipsis,
                                    ),
                                  ],
                                ),
                              ),
                              const SizedBox(width: 10),
                              _M3AdjacentPair(
                                gap: 8,
                                leftBuilder: (squeeze, onPress) =>
                                    _M3MorphButton(
                                  onTap: () => Navigator.pop(context, _draft),
                                  onPressChanged: onPress,
                                  neighborSqueeze: squeeze,
                                  color: Colors.white,
                                  height: 56,
                                  restRadius: BorderRadius.circular(28),
                                  pressedRadius: BorderRadius.circular(12),
                                  restPadding: const EdgeInsets.symmetric(
                                    horizontal: 22,
                                  ),
                                  pressedPadding: const EdgeInsets.symmetric(
                                    horizontal: 26,
                                  ),
                                  pressedScale: 0.97,
                                  child: Center(
                                    child: Text(
                                      'Save',
                                      style: AlloText.headline(
                                        color: const Color(0xFF1D36A8),
                                      ),
                                    ),
                                  ),
                                ),
                                rightBuilder: (squeeze, onPress) =>
                                    _M3MorphButton(
                                  onTap: () => Navigator.pop(context),
                                  onPressChanged: onPress,
                                  neighborSqueeze: squeeze,
                                  color: Colors.white.withValues(alpha: 0.14),
                                  width: 56,
                                  height: 56,
                                  restRadius: BorderRadius.circular(28),
                                  pressedRadius: BorderRadius.circular(16),
                                  pressedScale: 0.94,
                                  child: const Center(
                                    child: AlloSymbol(
                                      '✕',
                                      size: 19,
                                      color: Colors.white,
                                    ),
                                  ),
                                ),
                              ),
                            ],
                          ),
                        ],
                      ),
                    ),
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}

class _AssistantSettingsSheet extends StatefulWidget {
  const _AssistantSettingsSheet({
    required this.initialSettings,
    required this.cornerRadius,
  });

  final Map<String, dynamic> initialSettings;
  final double cornerRadius;

  @override
  State<_AssistantSettingsSheet> createState() =>
      _AssistantSettingsSheetState();
}

class _AssistantSettingsSheetState extends State<_AssistantSettingsSheet> {
  final ScrollController _sheetScroll = ScrollController();
  final ValueNotifier<double> _sheetBlurProgress = ValueNotifier<double>(0.0);

  late String _bubbleSize;
  late double _idleOpacity;
  late String _hubTheme;
  late bool _snapToEdge;
  late bool _haptics;
  late bool _autoDim;

  @override
  void initState() {
    super.initState();
    _bubbleSize = (widget.initialSettings['bubbleSize'] as String?) ?? 'medium';
    _idleOpacity =
        ((widget.initialSettings['idleOpacity'] as num?) ?? 0.92).toDouble();
    _hubTheme = (widget.initialSettings['hubTheme'] as String?) ?? 'dark';
    _snapToEdge = (widget.initialSettings['snapToEdge'] as bool?) ?? true;
    _haptics = (widget.initialSettings['haptics'] as bool?) ?? true;
    _autoDim = (widget.initialSettings['autoDim'] as bool?) ?? false;
    _sheetScroll.addListener(_onSheetScroll);
  }

  void _onSheetScroll() {
    final progress = (_sheetScroll.offset / 36.0).clamp(0.0, 1.0);
    if ((progress - _sheetBlurProgress.value).abs() > 0.005) {
      _sheetBlurProgress.value = progress;
    }
  }

  Map<String, dynamic> _currentDraftMap() => {
        'bubbleSize': _bubbleSize,
        'idleOpacity': _idleOpacity,
        'hubTheme': _hubTheme,
        'snapToEdge': _snapToEdge,
        'haptics': _haptics,
        'autoDim': _autoDim,
      };

  void _pushLivePreview() {
    AssistantBridge.setAssistantSettings(_currentDraftMap());
  }

  @override
  void dispose() {
    _sheetScroll.removeListener(_onSheetScroll);
    _sheetScroll.dispose();
    _sheetBlurProgress.dispose();
    super.dispose();
  }

  Widget _buildSegmentRow({
    required IconData icon,
    required Color iconColor,
    required String title,
    required String subtitle,
    required List<(String, String)> options,
    required String selectedValue,
    required ValueChanged<String> onSelected,
    required bool isFirst,
    required bool isLast,
  }) {
    final radius = BorderRadius.vertical(
      top: Radius.circular(isFirst ? 24 : 6),
      bottom: Radius.circular(isLast ? 24 : 6),
    );
    return Container(
      decoration: BoxDecoration(
        color: Colors.white.withValues(alpha: 0.07),
        borderRadius: radius,
      ),
      padding: const EdgeInsets.fromLTRB(16, 13, 16, 14),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            crossAxisAlignment: CrossAxisAlignment.center,
            children: [
              Icon(
                icon,
                size: 22,
                weight: 560,
                opticalSize: 20,
                color: iconColor,
              ),
              const SizedBox(width: 10),
              Expanded(
                child: Text(title, style: AlloText.listRow(color: Colors.white)),
              ),
            ],
          ),
          const SizedBox(height: 2),
          Text(
            subtitle,
            style: AlloText.footnote(
              color: Colors.white.withValues(alpha: 0.62),
            ),
          ),
          const SizedBox(height: 12),
          _M3ExpandedButtonGroup(
            itemCount: options.length,
            gap: 6,
            expandedRatio: 0.18,
            itemBuilder: (context, i, squeeze, onPressChanged) {
              final isSelected = selectedValue == options[i].$1;
              return _M3MorphButton(
                onTap: () => onSelected(options[i].$1),
                onPressChanged: onPressChanged,
                neighborSqueeze: squeeze,
                color: isSelected
                    ? Colors.white
                    : Colors.white.withValues(alpha: 0.09),
                height: 38,
                restRadius: BorderRadius.circular(19),
                pressedRadius: BorderRadius.circular(8),
                restPadding: const EdgeInsets.symmetric(horizontal: 8),
                pressedPadding: const EdgeInsets.symmetric(horizontal: 12),
                pressedScale: 0.96,
                child: Center(
                  child: Text(
                    options[i].$2,
                    style: AlloText.footnote(
                      color: isSelected
                          ? const Color(0xFF1D36A8)
                          : Colors.white.withValues(alpha: 0.85),
                      emphasized: true,
                    ),
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                  ),
                ),
              );
            },
          ),
        ],
      ),
    );
  }

  Widget _buildToggleRow({
    required IconData icon,
    required Color iconColor,
    required String title,
    required String subtitle,
    required bool value,
    required ValueChanged<bool> onChanged,
    required bool isFirst,
    required bool isLast,
  }) {
    final restRadius = BorderRadius.vertical(
      top: Radius.circular(isFirst ? 24 : 6),
      bottom: Radius.circular(isLast ? 24 : 6),
    );
    final pressedRadius = BorderRadius.vertical(
      top: Radius.circular(isFirst ? 14 : 10),
      bottom: Radius.circular(isLast ? 14 : 10),
    );
    return _M3MorphButton(
      onTap: () => onChanged(!value),
      color: Colors.white.withValues(alpha: 0.07),
      restRadius: restRadius,
      pressedRadius: pressedRadius,
      restPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 10),
      pressedPadding: const EdgeInsets.symmetric(horizontal: 19, vertical: 10),
      pressedScale: 0.985,
      child: Row(
          crossAxisAlignment: CrossAxisAlignment.center,
          children: [
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Row(
                    crossAxisAlignment: CrossAxisAlignment.center,
                    children: [
                      Icon(
                        icon,
                        size: 22,
                        weight: 560,
                        opticalSize: 20,
                        color: iconColor,
                      ),
                      const SizedBox(width: 10),
                      Expanded(
                        child: Text(
                          title,
                          style: AlloText.listRow(color: Colors.white),
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 2),
                  Text(
                    subtitle,
                    style: AlloText.footnote(
                      color: Colors.white.withValues(alpha: 0.62),
                    ),
                  ),
                ],
              ),
            ),
            const SizedBox(width: 8),
            IgnorePointer(
              child: Switch.adaptive(
                value: value,
                activeThumbColor: Colors.white,
                activeTrackColor: const Color(0xFF0A74FF),
                onChanged: (_) {},
              ),
            ),
          ],
        ),
      );
  }

  @override
  Widget build(BuildContext context) {
    final sheetHeight = MediaQuery.of(context).size.height * 0.78;
    final opacityPct = (_idleOpacity * 100).round();

    return Padding(
      padding: const EdgeInsets.fromLTRB(8, 0, 8, 8),
      child: ClipRRect(
        borderRadius: BorderRadius.circular(widget.cornerRadius),
        child: Material(
          color: const Color(0xFF101929),
          child: SizedBox(
            height: sheetHeight,
            child: Stack(
              children: [
                ListView(
                  controller: _sheetScroll,
                  physics: const BouncingScrollPhysics(
                    parent: AlwaysScrollableScrollPhysics(),
                  ),
                  padding: const EdgeInsets.fromLTRB(20, 118, 20, 32),
                  children: [
                    Padding(
                      padding: const EdgeInsets.fromLTRB(14, 4, 14, 8),
                      child: Text(
                        'APPEARANCE',
                        style: AlloText.sectionHeader(
                          color: Colors.white.withValues(alpha: 0.60),
                        ),
                      ),
                    ),
                    _buildSegmentRow(
                      icon: Symbols.touch_app_rounded,
                      iconColor: const Color(0xFFF3ECD2),
                      title: 'Bubble size',
                      subtitle: 'Floating button diameter on screen',
                      options: const [
                        ('small', 'Small'),
                        ('medium', 'Medium'),
                        ('large', 'Large'),
                      ],
                      selectedValue: _bubbleSize,
                      onSelected: (v) {
                        setState(() => _bubbleSize = v);
                        _pushLivePreview();
                      },
                      isFirst: true,
                      isLast: false,
                    ),
                    const SizedBox(height: 3),
                    _buildSegmentRow(
                      icon: Symbols.palette_rounded,
                      iconColor: const Color(0xFFDDD8F8),
                      title: 'Radial hub theme',
                      subtitle: 'Surface style for the floating overlay',
                      options: const [
                        ('dark', 'Dark'),
                        ('blue', 'Blue'),
                        ('light', 'Light'),
                      ],
                      selectedValue: _hubTheme,
                      onSelected: (v) {
                        setState(() => _hubTheme = v);
                        _pushLivePreview();
                      },
                      isFirst: false,
                      isLast: false,
                    ),
                    const SizedBox(height: 3),
                    // Idle opacity slider row
                    Container(
                      decoration: BoxDecoration(
                        color: Colors.white.withValues(alpha: 0.07),
                        borderRadius: const BorderRadius.vertical(
                          top: Radius.circular(6),
                          bottom: Radius.circular(24),
                        ),
                      ),
                      padding: const EdgeInsets.fromLTRB(16, 13, 16, 8),
                      child: Column(
                        children: [
                          Row(
                            crossAxisAlignment: CrossAxisAlignment.center,
                            children: [
                              const Icon(
                                Symbols.opacity_rounded,
                                size: 22,
                                weight: 560,
                                opticalSize: 20,
                                color: Color(0xFFD2EAF8),
                              ),
                              const SizedBox(width: 10),
                              Expanded(
                                child: Text(
                                  'Bubble opacity',
                                  style: AlloText.listRow(color: Colors.white),
                                ),
                              ),
                              Text(
                                '$opacityPct%',
                                style: AlloText.footnote(
                                  color: Colors.white.withValues(alpha: 0.68),
                                  tabular: true,
                                ),
                              ),
                            ],
                          ),
                          Slider(
                            value: _idleOpacity.clamp(0.4, 1.0),
                            min: 0.4,
                            max: 1.0,
                            divisions: 12,
                            activeColor: const Color(0xFF0A74FF),
                            inactiveColor: Colors.white.withValues(alpha: 0.16),
                            onChanged: (v) {
                              setState(() => _idleOpacity = v);
                              _pushLivePreview();
                            },
                          ),
                        ],
                      ),
                    ),

                    const SizedBox(height: 24),
                    Padding(
                      padding: const EdgeInsets.fromLTRB(14, 0, 14, 8),
                      child: Text(
                        'BEHAVIOR',
                        style: AlloText.sectionHeader(
                          color: Colors.white.withValues(alpha: 0.60),
                        ),
                      ),
                    ),
                    _buildToggleRow(
                      icon: Symbols.dock_to_right_rounded,
                      iconColor: const Color(0xFFD5EDE2),
                      title: 'Snap to edge',
                      subtitle: 'Dock the bubble to the nearest screen side',
                      value: _snapToEdge,
                      onChanged: (v) {
                        setState(() => _snapToEdge = v);
                        _pushLivePreview();
                      },
                      isFirst: true,
                      isLast: false,
                    ),
                    const SizedBox(height: 3),
                    _buildToggleRow(
                      icon: Symbols.vibration_rounded,
                      iconColor: const Color(0xFFF0D9E8),
                      title: 'Haptic feedback',
                      subtitle: 'Subtle vibration when tapping shortcuts',
                      value: _haptics,
                      onChanged: (v) {
                        setState(() => _haptics = v);
                        _pushLivePreview();
                      },
                      isFirst: false,
                      isLast: false,
                    ),
                    const SizedBox(height: 3),
                    _buildToggleRow(
                      icon: Symbols.brightness_4_rounded,
                      iconColor: const Color(0xFFF2DFD3),
                      title: 'Auto-dim when idle',
                      subtitle: 'Fade the floating bubble when unused',
                      value: _autoDim,
                      onChanged: (v) {
                        setState(() => _autoDim = v);
                        _pushLivePreview();
                      },
                      isFirst: false,
                      isLast: true,
                    ),
                    Padding(
                      padding: const EdgeInsets.fromLTRB(14, 8, 14, 0),
                      child: Text(
                        'Changes apply immediately to your running floating assistant.',
                        style: AlloText.footnote(
                          color: Colors.white.withValues(alpha: 0.56),
                        ),
                      ),
                    ),
                  ],
                ),

                // Pinned iOS Large App Bar with progressive blur + Medium Save & Cancel on right
                Positioned(
                  top: 0,
                  left: 0,
                  right: 0,
                  child: _ProgressiveBlurTopBar(
                    scrollProgress: _sheetBlurProgress,
                    tintColor: const Color(0xFF101929),
                    child: Padding(
                      padding: const EdgeInsets.fromLTRB(20, 10, 16, 16),
                      child: Column(
                        children: [
                          Container(
                            width: 36,
                            height: 4,
                            margin: const EdgeInsets.only(bottom: 12),
                            decoration: BoxDecoration(
                              color: Colors.white.withValues(alpha: 0.28),
                              borderRadius: BorderRadius.circular(999),
                            ),
                          ),
                          Row(
                            crossAxisAlignment: CrossAxisAlignment.center,
                            children: [
                              Expanded(
                                child: Column(
                                  crossAxisAlignment: CrossAxisAlignment.start,
                                  mainAxisSize: MainAxisSize.min,
                                  children: [
                                    Text(
                                      'ASSISTANT',
                                      style: AlloText.sheetLargeTitle(
                                        color: Colors.white,
                                      ),
                                      maxLines: 1,
                                      overflow: TextOverflow.ellipsis,
                                    ),
                                    const SizedBox(height: 2),
                                    Text(
                                      'Overlay & behavior',
                                      style: AlloText.footnote(
                                        color: Colors.white
                                            .withValues(alpha: 0.62),
                                      ),
                                      maxLines: 1,
                                      overflow: TextOverflow.ellipsis,
                                    ),
                                  ],
                                ),
                              ),
                              const SizedBox(width: 10),
                              _M3AdjacentPair(
                                gap: 8,
                                leftBuilder: (squeeze, onPress) =>
                                    _M3MorphButton(
                                  onTap: () => Navigator.pop(context, {
                                    'bubbleSize': _bubbleSize,
                                    'idleOpacity': _idleOpacity,
                                    'hubTheme': _hubTheme,
                                    'snapToEdge': _snapToEdge,
                                    'haptics': _haptics,
                                    'autoDim': _autoDim,
                                  }),
                                  onPressChanged: onPress,
                                  neighborSqueeze: squeeze,
                                  color: Colors.white,
                                  height: 56,
                                  restRadius: BorderRadius.circular(28),
                                  pressedRadius: BorderRadius.circular(12),
                                  restPadding: const EdgeInsets.symmetric(
                                    horizontal: 22,
                                  ),
                                  pressedPadding: const EdgeInsets.symmetric(
                                    horizontal: 26,
                                  ),
                                  pressedScale: 0.97,
                                  child: Center(
                                    child: Text(
                                      'Save',
                                      style: AlloText.headline(
                                        color: const Color(0xFF1D36A8),
                                      ),
                                    ),
                                  ),
                                ),
                                rightBuilder: (squeeze, onPress) =>
                                    _M3MorphButton(
                                  onTap: () => Navigator.pop(context),
                                  onPressChanged: onPress,
                                  neighborSqueeze: squeeze,
                                  color: Colors.white.withValues(alpha: 0.14),
                                  width: 56,
                                  height: 56,
                                  restRadius: BorderRadius.circular(28),
                                  pressedRadius: BorderRadius.circular(16),
                                  pressedScale: 0.94,
                                  child: const Center(
                                    child: AlloSymbol(
                                      '✕',
                                      size: 19,
                                      color: Colors.white,
                                    ),
                                  ),
                                ),
                              ),
                            ],
                          ),
                        ],
                      ),
                    ),
                  ),
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}

class _HeaderIconSpec {
  const _HeaderIconSpec({
    this.icon,
    this.symbol,
    required this.label,
    required this.bg,
    required this.fg,
  }) : assert(icon != null || symbol != null);

  final IconData? icon;
  final String? symbol;
  final String label;
  final Color bg;
  final Color fg;
}

/// Battery-optimized radial arc marquee:
/// - Isolated in a RepaintBoundary + ValueNotifier (no parent rebuilds)
/// - Automatically mutes its Ticker when backgrounded, off-screen, or covered by a sheet.
class _RadialArcIconMarquee extends StatefulWidget {
  const _RadialArcIconMarquee({
    required this.items,
    required this.activeNotifier,
  });

  final List<_HeaderIconSpec> items;
  final ValueNotifier<bool> activeNotifier;

  @override
  State<_RadialArcIconMarquee> createState() => _RadialArcIconMarqueeState();
}

class _RadialArcIconMarqueeState extends State<_RadialArcIconMarquee>
    with SingleTickerProviderStateMixin {
  static const double _radiansPerSecond = 0.11;
  static const double _stepRadians = 0.36;
  static const double _badgeSize = 86.0;

  late final Ticker _ticker;
  final ValueNotifier<double> _phaseNotifier = ValueNotifier<double>(0.0);
  Duration _lastElapsed = Duration.zero;
  bool _userDragging = false;

  @override
  void initState() {
    super.initState();
    _ticker = createTicker(_onTick);
    widget.activeNotifier.addListener(_syncTicker);
    _syncTicker();
  }

  void _syncTicker() {
    final active = widget.activeNotifier.value;
    if (active) {
      _lastElapsed = Duration.zero;
      if (!_ticker.isActive) _ticker.start();
    } else {
      if (_ticker.isActive) _ticker.stop();
    }
  }

  void _onTick(Duration elapsed) {
    if (_lastElapsed == Duration.zero) {
      _lastElapsed = elapsed;
      return;
    }
    final dt = (elapsed - _lastElapsed).inMicroseconds / 1000000.0;
    _lastElapsed = elapsed;
    if (!_userDragging && dt > 0 && dt < 0.2) {
      _phaseNotifier.value += _radiansPerSecond * dt;
    }
  }

  @override
  void dispose() {
    widget.activeNotifier.removeListener(_syncTicker);
    _ticker.dispose();
    _phaseNotifier.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final count = widget.items.length;
    final totalArc = count * _stepRadians;

    return RepaintBoundary(
      child: SizedBox(
        height: 186,
        child: LayoutBuilder(
          builder: (context, constraints) {
            final width = constraints.maxWidth;
            final radius = width * 0.92;
            final centerX = width / 2.0;
            final centerY = radius + 60.0;
            const visibleHalfAngle = 1.05;

            return ShaderMask(
              shaderCallback: (bounds) => const LinearGradient(
                begin: Alignment.centerLeft,
                end: Alignment.centerRight,
                colors: [
                  Colors.transparent,
                  Colors.black,
                  Colors.black,
                  Colors.transparent,
                ],
                stops: [0.0, 0.20, 0.80, 1.0],
              ).createShader(bounds),
              blendMode: BlendMode.dstIn,
              child: GestureDetector(
                behavior: HitTestBehavior.translucent,
                onHorizontalDragStart: (_) => _userDragging = true,
                onHorizontalDragUpdate: (details) {
                  _phaseNotifier.value += details.delta.dx / radius;
                },
                onHorizontalDragEnd: (_) => _userDragging = false,
                onHorizontalDragCancel: () => _userDragging = false,
                child: ValueListenableBuilder<double>(
                  valueListenable: _phaseNotifier,
                  builder: (context, phase, _) {
                    final positionedItems = <({double dist, Widget child})>[];

                    for (int i = 0; i < count; i++) {
                      final raw =
                          ((i * _stepRadians + phase) % totalArc + totalArc) %
                              totalArc;
                      final theta = raw - totalArc / 2.0;
                      final absTheta = theta.abs();
                      if (absTheta > visibleHalfAngle) continue;

                      final item = widget.items[i];
                      final x = centerX + radius * math.sin(theta);
                      final y = centerY - radius * math.cos(theta);
                      final norm = (absTheta / visibleHalfAngle).clamp(0.0, 1.0);
                      final scale = 1.04 - (norm * norm * 0.26);
                      final edgeFade =
                          (1.0 - math.pow(norm, 2.2)).clamp(0.0, 1.0).toDouble();

                      const itemBoxWidth = 104.0;
                      const itemBoxHeight = 122.0;

                      positionedItems.add((
                        dist: absTheta,
                        child: Positioned(
                          left: x - itemBoxWidth / 2.0,
                          top: y - itemBoxHeight / 2.0,
                          width: itemBoxWidth,
                          height: itemBoxHeight,
                          child: Opacity(
                            opacity: edgeFade,
                            child: Transform.rotate(
                              angle: theta * 0.42,
                              child: Transform.scale(
                                scale: scale,
                                child: Column(
                                  mainAxisAlignment: MainAxisAlignment.center,
                                  children: [
                                    _M3IconBadge(
                                      icon: item.icon,
                                      symbol: item.symbol,
                                      backgroundColor: item.bg,
                                      iconColor: item.fg,
                                      size: _badgeSize,
                                      symbolSize: 34,
                                    ),
                                    const SizedBox(height: 8),
                                    Text(
                                      item.label,
                                      style: AlloText.caption1(
                                        color:
                                            Colors.white.withValues(alpha: 0.92),
                                      ),
                                      maxLines: 1,
                                      overflow: TextOverflow.ellipsis,
                                    ),
                                  ],
                                ),
                              ),
                            ),
                          ),
                        ),
                      ));
                    }

                    positionedItems.sort((a, b) => b.dist.compareTo(a.dist));

                    return Stack(
                      clipBehavior: Clip.none,
                      children: positionedItems.map((e) => e.child).toList(),
                    );
                  },
                ),
              ),
            );
          },
        ),
      ),
    );
  }
}

class _PermissionTile extends StatefulWidget {
  const _PermissionTile({
    required this.icon,
    required this.badgeBg,
    required this.badgeFg,
    required this.title,
    required this.subtitle,
    required this.granted,
    required this.loading,
    required this.borderRadius,
    required this.onTap,
  });

  final IconData icon;
  final Color badgeBg;
  final Color badgeFg;
  final String title;
  final String subtitle;
  final bool granted;
  final bool loading;
  final BorderRadius borderRadius;
  final VoidCallback onTap;

  @override
  State<_PermissionTile> createState() => _PermissionTileState();
}

class _PermissionTileState extends State<_PermissionTile> {
  final GlobalKey _textColumnKey = GlobalKey();
  double _badgeSize = 58.0;

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) => _syncBadgeSize());
  }

  @override
  void didUpdateWidget(covariant _PermissionTile oldWidget) {
    super.didUpdateWidget(oldWidget);
    WidgetsBinding.instance.addPostFrameCallback((_) => _syncBadgeSize());
  }

  void _syncBadgeSize() {
    if (!mounted) return;
    final box = _textColumnKey.currentContext?.findRenderObject() as RenderBox?;
    if (box == null || !box.hasSize) return;
    final measured = box.size.height.clamp(40.0, 76.0);
    if ((measured - _badgeSize).abs() > 0.5) {
      setState(() => _badgeSize = measured);
    }
  }

  @override
  Widget build(BuildContext context) {
    final topIsOuter = widget.borderRadius.topLeft.x > 12;
    final bottomIsOuter = widget.borderRadius.bottomLeft.x > 12;
    final pressedRadius = BorderRadius.vertical(
      top: Radius.circular(topIsOuter ? 14 : 10),
      bottom: Radius.circular(bottomIsOuter ? 14 : 10),
    );
    return _M3MorphButton(
      onTap: widget.onTap,
      color: Colors.white.withValues(alpha: 0.16),
      restRadius: widget.borderRadius,
      pressedRadius: pressedRadius,
      restPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 14),
      pressedPadding: const EdgeInsets.symmetric(horizontal: 19, vertical: 14),
      pressedScale: 0.985,
      child: Row(
            crossAxisAlignment: CrossAxisAlignment.center,
            children: [
              _M3IconBadge(
                icon: widget.icon,
                backgroundColor: widget.badgeBg,
                iconColor: widget.badgeFg,
                size: _badgeSize,
                symbolSize: 17,
              ),
              const SizedBox(width: 14),
              Expanded(
                child: Column(
                  key: _textColumnKey,
                  crossAxisAlignment: CrossAxisAlignment.start,
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Text(
                      widget.title,
                      style: AlloText.listRow(color: Colors.white),
                    ),
                    const SizedBox(height: 2),
                    Text(
                      widget.subtitle,
                      style: AlloText.footnote(
                        color: Colors.white.withValues(alpha: 0.76),
                      ),
                    ),
                  ],
                ),
              ),
              const SizedBox(width: 8),
              if (widget.loading)
                const SizedBox(
                  width: 17,
                  height: 17,
                  child: CircularProgressIndicator(
                    strokeWidth: 2,
                    color: Colors.white,
                  ),
                )
              else
                AlloSymbol(
                  widget.granted ? '✓' : '›',
                  size: 17,
                  weight: widget.granted ? 720 : 600,
                  color: widget.granted
                      ? const Color(0xFFD5EDE2)
                      : Colors.white.withValues(alpha: 0.85),
                ),
            ],
          ),
        );
  }
}
