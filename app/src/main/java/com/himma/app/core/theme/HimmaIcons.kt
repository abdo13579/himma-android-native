package com.himma.app.core.theme

import androidx.compose.material.icons.materialIcon
import androidx.compose.material.icons.materialPath
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Lightweight subset of the 40 Material extended icons used by Himma,
 * replacing the full ~2,200-icon `material-icons-extended` dependency.
 */
object HimmaIcons {
    object AutoMirroredRounded {
        private var _listAlt: ImageVector? = null
        val ListAlt: ImageVector
            get() {
                if (_listAlt != null) return _listAlt!!
                _listAlt = materialIcon(name = "AutoMirroredRounded.ListAlt", autoMirror = true) {
                    materialPath {
                        moveTo(12.0f, 9.0f)
                        horizontalLineToRelative(4.0f)
                        curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                        reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
                        horizontalLineToRelative(-4.0f)
                        curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                        reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
                        close()
                        moveTo(12.0f, 13.0f)
                        horizontalLineToRelative(4.0f)
                        curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                        reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
                        horizontalLineToRelative(-4.0f)
                        curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                        reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
                        close()
                        moveTo(12.0f, 17.0f)
                        horizontalLineToRelative(4.0f)
                        curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                        reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
                        horizontalLineToRelative(-4.0f)
                        curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                        reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
                        close()
                        moveTo(7.0f, 7.0f)
                        horizontalLineToRelative(2.0f)
                        verticalLineToRelative(2.0f)
                        lineTo(7.0f, 9.0f)
                        close()
                        moveTo(7.0f, 11.0f)
                        horizontalLineToRelative(2.0f)
                        verticalLineToRelative(2.0f)
                        lineTo(7.0f, 13.0f)
                        close()
                        moveTo(7.0f, 15.0f)
                        horizontalLineToRelative(2.0f)
                        verticalLineToRelative(2.0f)
                        lineTo(7.0f, 17.0f)
                        close()
                        moveTo(20.0f, 3.0f)
                        lineTo(4.0f, 3.0f)
                        curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                        verticalLineToRelative(16.0f)
                        curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                        horizontalLineToRelative(16.0f)
                        curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                        lineTo(21.0f, 4.0f)
                        curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                        close()
                        moveTo(19.0f, 19.0f)
                        lineTo(5.0f, 19.0f)
                        lineTo(5.0f, 5.0f)
                        horizontalLineToRelative(14.0f)
                        verticalLineToRelative(14.0f)
                        close()
                    }
                }
                return _listAlt!!
            }

    }

    object Outlined {
        private var _backup: ImageVector? = null
        val Backup: ImageVector
            get() {
                if (_backup != null) return _backup!!
                _backup = materialIcon(name = "Outlined.Backup") {
                    materialPath {
                        moveTo(19.35f, 10.04f)
                        curveTo(18.67f, 6.59f, 15.64f, 4.0f, 12.0f, 4.0f)
                        curveTo(9.11f, 4.0f, 6.6f, 5.64f, 5.35f, 8.04f)
                        curveTo(2.34f, 8.36f, 0.0f, 10.91f, 0.0f, 14.0f)
                        curveToRelative(0.0f, 3.31f, 2.69f, 6.0f, 6.0f, 6.0f)
                        horizontalLineToRelative(13.0f)
                        curveToRelative(2.76f, 0.0f, 5.0f, -2.24f, 5.0f, -5.0f)
                        curveToRelative(0.0f, -2.64f, -2.05f, -4.78f, -4.65f, -4.96f)
                        close()
                        moveTo(19.0f, 18.0f)
                        horizontalLineTo(6.0f)
                        curveToRelative(-2.21f, 0.0f, -4.0f, -1.79f, -4.0f, -4.0f)
                        curveToRelative(0.0f, -2.05f, 1.53f, -3.76f, 3.56f, -3.97f)
                        lineToRelative(1.07f, -0.11f)
                        lineToRelative(0.5f, -0.95f)
                        curveTo(8.08f, 7.14f, 9.94f, 6.0f, 12.0f, 6.0f)
                        curveToRelative(2.62f, 0.0f, 4.88f, 1.86f, 5.39f, 4.43f)
                        lineToRelative(0.3f, 1.5f)
                        lineToRelative(1.53f, 0.11f)
                        curveToRelative(1.56f, 0.1f, 2.78f, 1.41f, 2.78f, 2.96f)
                        curveToRelative(0.0f, 1.65f, -1.35f, 3.0f, -3.0f, 3.0f)
                        close()
                        moveTo(8.0f, 13.0f)
                        horizontalLineToRelative(2.55f)
                        verticalLineToRelative(3.0f)
                        horizontalLineToRelative(2.9f)
                        verticalLineToRelative(-3.0f)
                        horizontalLineTo(16.0f)
                        lineToRelative(-4.0f, -4.0f)
                        close()
                    }
                }
                return _backup!!
            }

        private var _deleteOutline: ImageVector? = null
        val DeleteOutline: ImageVector
            get() {
                if (_deleteOutline != null) return _deleteOutline!!
                _deleteOutline = materialIcon(name = "Outlined.DeleteOutline") {
                    materialPath {
                        moveTo(6.0f, 19.0f)
                        curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
                        horizontalLineToRelative(8.0f)
                        curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
                        lineTo(18.0f, 7.0f)
                        lineTo(6.0f, 7.0f)
                        verticalLineToRelative(12.0f)
                        close()
                        moveTo(8.0f, 9.0f)
                        horizontalLineToRelative(8.0f)
                        verticalLineToRelative(10.0f)
                        lineTo(8.0f, 19.0f)
                        lineTo(8.0f, 9.0f)
                        close()
                        moveTo(15.5f, 4.0f)
                        lineToRelative(-1.0f, -1.0f)
                        horizontalLineToRelative(-5.0f)
                        lineToRelative(-1.0f, 1.0f)
                        lineTo(5.0f, 4.0f)
                        verticalLineToRelative(2.0f)
                        horizontalLineToRelative(14.0f)
                        lineTo(19.0f, 4.0f)
                        horizontalLineToRelative(-3.5f)
                        close()
                    }
                }
                return _deleteOutline!!
            }

        private var _fitnessCenter: ImageVector? = null
        val FitnessCenter: ImageVector
            get() {
                if (_fitnessCenter != null) return _fitnessCenter!!
                _fitnessCenter = materialIcon(name = "Outlined.FitnessCenter") {
                    materialPath {
                        moveTo(20.57f, 14.86f)
                        lineTo(22.0f, 13.43f)
                        lineTo(20.57f, 12.0f)
                        lineTo(17.0f, 15.57f)
                        lineTo(8.43f, 7.0f)
                        lineTo(12.0f, 3.43f)
                        lineTo(10.57f, 2.0f)
                        lineTo(9.14f, 3.43f)
                        lineTo(7.71f, 2.0f)
                        lineTo(5.57f, 4.14f)
                        lineTo(4.14f, 2.71f)
                        lineTo(2.71f, 4.14f)
                        lineToRelative(1.43f, 1.43f)
                        lineTo(2.0f, 7.71f)
                        lineToRelative(1.43f, 1.43f)
                        lineTo(2.0f, 10.57f)
                        lineTo(3.43f, 12.0f)
                        lineTo(7.0f, 8.43f)
                        lineTo(15.57f, 17.0f)
                        lineTo(12.0f, 20.57f)
                        lineTo(13.43f, 22.0f)
                        lineToRelative(1.43f, -1.43f)
                        lineTo(16.29f, 22.0f)
                        lineToRelative(2.14f, -2.14f)
                        lineToRelative(1.43f, 1.43f)
                        lineToRelative(1.43f, -1.43f)
                        lineToRelative(-1.43f, -1.43f)
                        lineTo(22.0f, 16.29f)
                        lineToRelative(-1.43f, -1.43f)
                        close()
                    }
                }
                return _fitnessCenter!!
            }

        private var _history: ImageVector? = null
        val History: ImageVector
            get() {
                if (_history != null) return _history!!
                _history = materialIcon(name = "Outlined.History") {
                    materialPath {
                        moveTo(13.0f, 3.0f)
                        curveToRelative(-4.97f, 0.0f, -9.0f, 4.03f, -9.0f, 9.0f)
                        lineTo(1.0f, 12.0f)
                        lineToRelative(3.89f, 3.89f)
                        lineToRelative(0.07f, 0.14f)
                        lineTo(9.0f, 12.0f)
                        lineTo(6.0f, 12.0f)
                        curveToRelative(0.0f, -3.87f, 3.13f, -7.0f, 7.0f, -7.0f)
                        reflectiveCurveToRelative(7.0f, 3.13f, 7.0f, 7.0f)
                        reflectiveCurveToRelative(-3.13f, 7.0f, -7.0f, 7.0f)
                        curveToRelative(-1.93f, 0.0f, -3.68f, -0.79f, -4.94f, -2.06f)
                        lineToRelative(-1.42f, 1.42f)
                        curveTo(8.27f, 19.99f, 10.51f, 21.0f, 13.0f, 21.0f)
                        curveToRelative(4.97f, 0.0f, 9.0f, -4.03f, 9.0f, -9.0f)
                        reflectiveCurveToRelative(-4.03f, -9.0f, -9.0f, -9.0f)
                        close()
                        moveTo(12.0f, 8.0f)
                        verticalLineToRelative(5.0f)
                        lineToRelative(4.25f, 2.52f)
                        lineToRelative(0.77f, -1.28f)
                        lineToRelative(-3.52f, -2.09f)
                        lineTo(13.5f, 8.0f)
                        close()
                    }
                }
                return _history!!
            }

        private var _lightbulb: ImageVector? = null
        val Lightbulb: ImageVector
            get() {
                if (_lightbulb != null) return _lightbulb!!
                _lightbulb = materialIcon(name = "Outlined.Lightbulb") {
                    materialPath {
                        moveTo(9.0f, 21.0f)
                        curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                        horizontalLineToRelative(4.0f)
                        curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                        verticalLineToRelative(-1.0f)
                        lineTo(9.0f, 20.0f)
                        verticalLineToRelative(1.0f)
                        close()
                        moveTo(12.0f, 2.0f)
                        curveTo(8.14f, 2.0f, 5.0f, 5.14f, 5.0f, 9.0f)
                        curveToRelative(0.0f, 2.38f, 1.19f, 4.47f, 3.0f, 5.74f)
                        lineTo(8.0f, 17.0f)
                        curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                        horizontalLineToRelative(6.0f)
                        curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                        verticalLineToRelative(-2.26f)
                        curveToRelative(1.81f, -1.27f, 3.0f, -3.36f, 3.0f, -5.74f)
                        curveToRelative(0.0f, -3.86f, -3.14f, -7.0f, -7.0f, -7.0f)
                        close()
                        moveTo(14.85f, 13.1f)
                        lineToRelative(-0.85f, 0.6f)
                        lineTo(14.0f, 16.0f)
                        horizontalLineToRelative(-4.0f)
                        verticalLineToRelative(-2.3f)
                        lineToRelative(-0.85f, -0.6f)
                        curveTo(7.8f, 12.16f, 7.0f, 10.63f, 7.0f, 9.0f)
                        curveToRelative(0.0f, -2.76f, 2.24f, -5.0f, 5.0f, -5.0f)
                        reflectiveCurveToRelative(5.0f, 2.24f, 5.0f, 5.0f)
                        curveToRelative(0.0f, 1.63f, -0.8f, 3.16f, -2.15f, 4.1f)
                        close()
                    }
                }
                return _lightbulb!!
            }

        private var _monitorWeight: ImageVector? = null
        val MonitorWeight: ImageVector
            get() {
                if (_monitorWeight != null) return _monitorWeight!!
                _monitorWeight = materialIcon(name = "Outlined.MonitorWeight") {
                    materialPath {
                        moveTo(19.0f, 3.0f)
                        horizontalLineTo(5.0f)
                        curveTo(3.9f, 3.0f, 3.0f, 3.9f, 3.0f, 5.0f)
                        verticalLineToRelative(14.0f)
                        curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
                        horizontalLineToRelative(14.0f)
                        curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
                        verticalLineTo(5.0f)
                        curveTo(21.0f, 3.9f, 20.1f, 3.0f, 19.0f, 3.0f)
                        close()
                        moveTo(19.0f, 19.0f)
                        horizontalLineTo(5.0f)
                        verticalLineTo(5.0f)
                        horizontalLineToRelative(14.0f)
                        verticalLineTo(19.0f)
                        close()
                        moveTo(12.0f, 6.0f)
                        curveToRelative(-1.66f, 0.0f, -3.0f, 1.34f, -3.0f, 3.0f)
                        reflectiveCurveToRelative(1.34f, 3.0f, 3.0f, 3.0f)
                        reflectiveCurveToRelative(3.0f, -1.34f, 3.0f, -3.0f)
                        reflectiveCurveTo(13.66f, 6.0f, 12.0f, 6.0f)
                        close()
                        moveTo(11.0f, 9.5f)
                        horizontalLineToRelative(-1.0f)
                        verticalLineToRelative(-1.0f)
                        horizontalLineToRelative(1.0f)
                        verticalLineTo(9.5f)
                        close()
                        moveTo(12.5f, 9.5f)
                        horizontalLineToRelative(-1.0f)
                        verticalLineToRelative(-1.0f)
                        horizontalLineToRelative(1.0f)
                        verticalLineTo(9.5f)
                        close()
                        moveTo(14.0f, 9.5f)
                        horizontalLineToRelative(-1.0f)
                        verticalLineToRelative(-1.0f)
                        horizontalLineToRelative(1.0f)
                        verticalLineTo(9.5f)
                        close()
                    }
                }
                return _monitorWeight!!
            }

        private var _restore: ImageVector? = null
        val Restore: ImageVector
            get() {
                if (_restore != null) return _restore!!
                _restore = materialIcon(name = "Outlined.Restore") {
                    materialPath {
                        moveTo(13.0f, 3.0f)
                        curveToRelative(-4.97f, 0.0f, -9.0f, 4.03f, -9.0f, 9.0f)
                        lineTo(1.0f, 12.0f)
                        lineToRelative(4.0f, 3.99f)
                        lineTo(9.0f, 12.0f)
                        lineTo(6.0f, 12.0f)
                        curveToRelative(0.0f, -3.87f, 3.13f, -7.0f, 7.0f, -7.0f)
                        reflectiveCurveToRelative(7.0f, 3.13f, 7.0f, 7.0f)
                        reflectiveCurveToRelative(-3.13f, 7.0f, -7.0f, 7.0f)
                        curveToRelative(-1.93f, 0.0f, -3.68f, -0.79f, -4.94f, -2.06f)
                        lineToRelative(-1.42f, 1.42f)
                        curveTo(8.27f, 19.99f, 10.51f, 21.0f, 13.0f, 21.0f)
                        curveToRelative(4.97f, 0.0f, 9.0f, -4.03f, 9.0f, -9.0f)
                        reflectiveCurveToRelative(-4.03f, -9.0f, -9.0f, -9.0f)
                        close()
                        moveTo(12.0f, 8.0f)
                        verticalLineToRelative(5.0f)
                        lineToRelative(4.25f, 2.52f)
                        lineToRelative(0.77f, -1.28f)
                        lineToRelative(-3.52f, -2.09f)
                        lineTo(13.5f, 8.0f)
                        close()
                    }
                }
                return _restore!!
            }

        private var _tableChart: ImageVector? = null
        val TableChart: ImageVector
            get() {
                if (_tableChart != null) return _tableChart!!
                _tableChart = materialIcon(name = "Outlined.TableChart") {
                    materialPath {
                        moveTo(20.0f, 3.0f)
                        lineTo(5.0f, 3.0f)
                        curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
                        verticalLineToRelative(14.0f)
                        curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
                        horizontalLineToRelative(15.0f)
                        curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
                        lineTo(22.0f, 5.0f)
                        curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                        close()
                        moveTo(20.0f, 5.0f)
                        verticalLineToRelative(3.0f)
                        lineTo(5.0f, 8.0f)
                        lineTo(5.0f, 5.0f)
                        horizontalLineToRelative(15.0f)
                        close()
                        moveTo(15.0f, 19.0f)
                        horizontalLineToRelative(-5.0f)
                        verticalLineToRelative(-9.0f)
                        horizontalLineToRelative(5.0f)
                        verticalLineToRelative(9.0f)
                        close()
                        moveTo(5.0f, 10.0f)
                        horizontalLineToRelative(3.0f)
                        verticalLineToRelative(9.0f)
                        lineTo(5.0f, 19.0f)
                        verticalLineToRelative(-9.0f)
                        close()
                        moveTo(17.0f, 19.0f)
                        verticalLineToRelative(-9.0f)
                        horizontalLineToRelative(3.0f)
                        verticalLineToRelative(9.0f)
                        horizontalLineToRelative(-3.0f)
                        close()
                    }
                }
                return _tableChart!!
            }

    }

    object Rounded {
        private var _accessibilityNew: ImageVector? = null
        val AccessibilityNew: ImageVector
            get() {
                if (_accessibilityNew != null) return _accessibilityNew!!
                _accessibilityNew = materialIcon(name = "Rounded.AccessibilityNew") {
                    materialPath {
                        moveTo(20.75f, 6.99f)
                        curveToRelative(-0.14f, -0.55f, -0.69f, -0.87f, -1.24f, -0.75f)
                        curveToRelative(-2.38f, 0.53f, -5.03f, 0.76f, -7.51f, 0.76f)
                        reflectiveCurveToRelative(-5.13f, -0.23f, -7.51f, -0.76f)
                        curveToRelative(-0.55f, -0.12f, -1.1f, 0.2f, -1.24f, 0.75f)
                        curveToRelative(-0.14f, 0.56f, 0.2f, 1.13f, 0.75f, 1.26f)
                        curveToRelative(1.61f, 0.36f, 3.35f, 0.61f, 5.0f, 0.75f)
                        verticalLineToRelative(12.0f)
                        curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                        reflectiveCurveToRelative(1.0f, -0.45f, 1.0f, -1.0f)
                        verticalLineToRelative(-5.0f)
                        horizontalLineToRelative(2.0f)
                        verticalLineToRelative(5.0f)
                        curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                        reflectiveCurveToRelative(1.0f, -0.45f, 1.0f, -1.0f)
                        verticalLineTo(9.0f)
                        curveToRelative(1.65f, -0.14f, 3.39f, -0.39f, 4.99f, -0.75f)
                        curveToRelative(0.56f, -0.13f, 0.9f, -0.7f, 0.76f, -1.26f)
                        close()
                        moveTo(12.0f, 6.0f)
                        curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
                        reflectiveCurveToRelative(-0.9f, -2.0f, -2.0f, -2.0f)
                        reflectiveCurveToRelative(-2.0f, 0.9f, -2.0f, 2.0f)
                        reflectiveCurveToRelative(0.9f, 2.0f, 2.0f, 2.0f)
                        close()
                    }
                }
                return _accessibilityNew!!
            }

        private var _addCircleOutline: ImageVector? = null
        val AddCircleOutline: ImageVector
            get() {
                if (_addCircleOutline != null) return _addCircleOutline!!
                _addCircleOutline = materialIcon(name = "Rounded.AddCircleOutline") {
                    materialPath {
                        moveTo(12.0f, 7.0f)
                        curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                        verticalLineToRelative(3.0f)
                        lineTo(8.0f, 11.0f)
                        curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                        reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
                        horizontalLineToRelative(3.0f)
                        verticalLineToRelative(3.0f)
                        curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                        reflectiveCurveToRelative(1.0f, -0.45f, 1.0f, -1.0f)
                        verticalLineToRelative(-3.0f)
                        horizontalLineToRelative(3.0f)
                        curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                        reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
                        horizontalLineToRelative(-3.0f)
                        lineTo(13.0f, 8.0f)
                        curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                        close()
                        moveTo(12.0f, 2.0f)
                        curveTo(6.48f, 2.0f, 2.0f, 6.48f, 2.0f, 12.0f)
                        reflectiveCurveToRelative(4.48f, 10.0f, 10.0f, 10.0f)
                        reflectiveCurveToRelative(10.0f, -4.48f, 10.0f, -10.0f)
                        reflectiveCurveTo(17.52f, 2.0f, 12.0f, 2.0f)
                        close()
                        moveTo(12.0f, 20.0f)
                        curveToRelative(-4.41f, 0.0f, -8.0f, -3.59f, -8.0f, -8.0f)
                        reflectiveCurveToRelative(3.59f, -8.0f, 8.0f, -8.0f)
                        reflectiveCurveToRelative(8.0f, 3.59f, 8.0f, 8.0f)
                        reflectiveCurveToRelative(-3.59f, 8.0f, -8.0f, 8.0f)
                        close()
                    }
                }
                return _addCircleOutline!!
            }

        private var _addComment: ImageVector? = null
        val AddComment: ImageVector
            get() {
                if (_addComment != null) return _addComment!!
                _addComment = materialIcon(name = "Rounded.AddComment") {
                    materialPath {
                        moveTo(22.0f, 4.0f)
                        curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                        lineTo(4.0f, 2.0f)
                        curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
                        verticalLineToRelative(12.0f)
                        curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
                        horizontalLineToRelative(14.0f)
                        lineToRelative(4.0f, 4.0f)
                        lineTo(22.0f, 4.0f)
                        close()
                        moveTo(16.0f, 11.0f)
                        horizontalLineToRelative(-3.0f)
                        verticalLineToRelative(3.0f)
                        curveToRelative(0.0f, 0.55f, -0.45f, 1.0f, -1.0f, 1.0f)
                        reflectiveCurveToRelative(-1.0f, -0.45f, -1.0f, -1.0f)
                        verticalLineToRelative(-3.0f)
                        lineTo(8.0f, 11.0f)
                        curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
                        reflectiveCurveToRelative(0.45f, -1.0f, 1.0f, -1.0f)
                        horizontalLineToRelative(3.0f)
                        lineTo(11.0f, 6.0f)
                        curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
                        reflectiveCurveToRelative(1.0f, 0.45f, 1.0f, 1.0f)
                        verticalLineToRelative(3.0f)
                        horizontalLineToRelative(3.0f)
                        curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
                        reflectiveCurveToRelative(-0.45f, 1.0f, -1.0f, 1.0f)
                        close()
                    }
                }
                return _addComment!!
            }

        private var _autoAwesome: ImageVector? = null
        val AutoAwesome: ImageVector
            get() {
                if (_autoAwesome != null) return _autoAwesome!!
                _autoAwesome = materialIcon(name = "Rounded.AutoAwesome") {
                    materialPath {
                        moveTo(19.46f, 8.0f)
                        lineToRelative(0.79f, -1.75f)
                        lineTo(22.0f, 5.46f)
                        curveToRelative(0.39f, -0.18f, 0.39f, -0.73f, 0.0f, -0.91f)
                        lineToRelative(-1.75f, -0.79f)
                        lineTo(19.46f, 2.0f)
                        curveToRelative(-0.18f, -0.39f, -0.73f, -0.39f, -0.91f, 0.0f)
                        lineToRelative(-0.79f, 1.75f)
                        lineTo(16.0f, 4.54f)
                        curveToRelative(-0.39f, 0.18f, -0.39f, 0.73f, 0.0f, 0.91f)
                        lineToRelative(1.75f, 0.79f)
                        lineTo(18.54f, 8.0f)
                        curveTo(18.72f, 8.39f, 19.28f, 8.39f, 19.46f, 8.0f)
                        close()
                        moveTo(11.5f, 9.5f)
                        lineTo(9.91f, 6.0f)
                        curveTo(9.56f, 5.22f, 8.44f, 5.22f, 8.09f, 6.0f)
                        lineTo(6.5f, 9.5f)
                        lineTo(3.0f, 11.09f)
                        curveToRelative(-0.78f, 0.36f, -0.78f, 1.47f, 0.0f, 1.82f)
                        lineToRelative(3.5f, 1.59f)
                        lineTo(8.09f, 18.0f)
                        curveToRelative(0.36f, 0.78f, 1.47f, 0.78f, 1.82f, 0.0f)
                        lineToRelative(1.59f, -3.5f)
                        lineToRelative(3.5f, -1.59f)
                        curveToRelative(0.78f, -0.36f, 0.78f, -1.47f, 0.0f, -1.82f)
                        lineTo(11.5f, 9.5f)
                        close()
                        moveTo(18.54f, 16.0f)
                        lineToRelative(-0.79f, 1.75f)
                        lineTo(16.0f, 18.54f)
                        curveToRelative(-0.39f, 0.18f, -0.39f, 0.73f, 0.0f, 0.91f)
                        lineToRelative(1.75f, 0.79f)
                        lineTo(18.54f, 22.0f)
                        curveToRelative(0.18f, 0.39f, 0.73f, 0.39f, 0.91f, 0.0f)
                        lineToRelative(0.79f, -1.75f)
                        lineTo(22.0f, 19.46f)
                        curveToRelative(0.39f, -0.18f, 0.39f, -0.73f, 0.0f, -0.91f)
                        lineToRelative(-1.75f, -0.79f)
                        lineTo(19.46f, 16.0f)
                        curveTo(19.28f, 15.61f, 18.72f, 15.61f, 18.54f, 16.0f)
                        close()
                    }
                }
                return _autoAwesome!!
            }

        private var _bedtime: ImageVector? = null
        val Bedtime: ImageVector
            get() {
                if (_bedtime != null) return _bedtime!!
                _bedtime = materialIcon(name = "Rounded.Bedtime") {
                    materialPath {
                        moveTo(11.65f, 3.46f)
                        curveToRelative(0.27f, -0.71f, -0.36f, -1.45f, -1.12f, -1.34f)
                        curveToRelative(-5.52f, 0.8f, -9.47f, 6.07f, -8.34f, 11.88f)
                        curveToRelative(0.78f, 4.02f, 4.09f, 7.21f, 8.14f, 7.87f)
                        curveToRelative(3.74f, 0.61f, 7.16f, -0.87f, 9.32f, -3.44f)
                        curveToRelative(0.48f, -0.57f, 0.19f, -1.48f, -0.55f, -1.62f)
                        curveTo(13.08f, 15.66f, 9.42f, 9.27f, 11.65f, 3.46f)
                        close()
                    }
                }
                return _bedtime!!
            }

        private var _calendarMonth: ImageVector? = null
        val CalendarMonth: ImageVector
            get() {
                if (_calendarMonth != null) return _calendarMonth!!
                _calendarMonth = materialIcon(name = "Rounded.CalendarMonth") {
                    materialPath {
                        moveTo(17.0f, 2.0f)
                        curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                        verticalLineToRelative(1.0f)
                        horizontalLineTo(8.0f)
                        verticalLineTo(3.0f)
                        curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                        reflectiveCurveTo(6.0f, 2.45f, 6.0f, 3.0f)
                        verticalLineToRelative(1.0f)
                        horizontalLineTo(5.0f)
                        curveTo(3.89f, 4.0f, 3.01f, 4.9f, 3.01f, 6.0f)
                        lineTo(3.0f, 20.0f)
                        curveToRelative(0.0f, 1.1f, 0.89f, 2.0f, 2.0f, 2.0f)
                        horizontalLineToRelative(14.0f)
                        curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
                        verticalLineTo(6.0f)
                        curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                        horizontalLineToRelative(-1.0f)
                        verticalLineTo(3.0f)
                        curveTo(18.0f, 2.45f, 17.55f, 2.0f, 17.0f, 2.0f)
                        close()
                        moveTo(19.0f, 20.0f)
                        horizontalLineTo(5.0f)
                        verticalLineTo(10.0f)
                        horizontalLineToRelative(14.0f)
                        verticalLineTo(20.0f)
                        close()
                        moveTo(11.0f, 13.0f)
                        curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
                        reflectiveCurveToRelative(1.0f, 0.45f, 1.0f, 1.0f)
                        reflectiveCurveToRelative(-0.45f, 1.0f, -1.0f, 1.0f)
                        reflectiveCurveTo(11.0f, 13.55f, 11.0f, 13.0f)
                        close()
                        moveTo(7.0f, 13.0f)
                        curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
                        reflectiveCurveToRelative(1.0f, 0.45f, 1.0f, 1.0f)
                        reflectiveCurveToRelative(-0.45f, 1.0f, -1.0f, 1.0f)
                        reflectiveCurveTo(7.0f, 13.55f, 7.0f, 13.0f)
                        close()
                        moveTo(15.0f, 13.0f)
                        curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
                        reflectiveCurveToRelative(1.0f, 0.45f, 1.0f, 1.0f)
                        reflectiveCurveToRelative(-0.45f, 1.0f, -1.0f, 1.0f)
                        reflectiveCurveTo(15.0f, 13.55f, 15.0f, 13.0f)
                        close()
                        moveTo(11.0f, 17.0f)
                        curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
                        reflectiveCurveToRelative(1.0f, 0.45f, 1.0f, 1.0f)
                        reflectiveCurveToRelative(-0.45f, 1.0f, -1.0f, 1.0f)
                        reflectiveCurveTo(11.0f, 17.55f, 11.0f, 17.0f)
                        close()
                        moveTo(7.0f, 17.0f)
                        curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
                        reflectiveCurveToRelative(1.0f, 0.45f, 1.0f, 1.0f)
                        reflectiveCurveToRelative(-0.45f, 1.0f, -1.0f, 1.0f)
                        reflectiveCurveTo(7.0f, 17.55f, 7.0f, 17.0f)
                        close()
                        moveTo(15.0f, 17.0f)
                        curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
                        reflectiveCurveToRelative(1.0f, 0.45f, 1.0f, 1.0f)
                        reflectiveCurveToRelative(-0.45f, 1.0f, -1.0f, 1.0f)
                        reflectiveCurveTo(15.0f, 17.55f, 15.0f, 17.0f)
                        close()
                    }
                }
                return _calendarMonth!!
            }

        private var _checkCircleOutline: ImageVector? = null
        val CheckCircleOutline: ImageVector
            get() {
                if (_checkCircleOutline != null) return _checkCircleOutline!!
                _checkCircleOutline = materialIcon(name = "Rounded.CheckCircleOutline") {
                    materialPath {
                        moveTo(12.0f, 2.0f)
                        curveTo(6.48f, 2.0f, 2.0f, 6.48f, 2.0f, 12.0f)
                        reflectiveCurveToRelative(4.48f, 10.0f, 10.0f, 10.0f)
                        reflectiveCurveToRelative(10.0f, -4.48f, 10.0f, -10.0f)
                        reflectiveCurveTo(17.52f, 2.0f, 12.0f, 2.0f)
                        close()
                        moveTo(12.0f, 20.0f)
                        curveToRelative(-4.41f, 0.0f, -8.0f, -3.59f, -8.0f, -8.0f)
                        reflectiveCurveToRelative(3.59f, -8.0f, 8.0f, -8.0f)
                        reflectiveCurveToRelative(8.0f, 3.59f, 8.0f, 8.0f)
                        reflectiveCurveToRelative(-3.59f, 8.0f, -8.0f, 8.0f)
                        close()
                        moveTo(15.88f, 8.29f)
                        lineTo(10.0f, 14.17f)
                        lineToRelative(-1.88f, -1.88f)
                        curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0.0f)
                        curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0.0f, 1.41f)
                        lineToRelative(2.59f, 2.59f)
                        curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0.0f)
                        lineTo(17.3f, 9.7f)
                        curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0.0f, -1.41f)
                        curveToRelative(-0.39f, -0.39f, -1.03f, -0.39f, -1.42f, 0.0f)
                        close()
                    }
                }
                return _checkCircleOutline!!
            }

        private var _cloudSync: ImageVector? = null
        val CloudSync: ImageVector
            get() {
                if (_cloudSync != null) return _cloudSync!!
                _cloudSync = materialIcon(name = "Rounded.CloudSync") {
                    materialPath {
                        moveTo(24.0f, 17.48f)
                        curveToRelative(0.0f, 1.38f, -1.12f, 2.5f, -2.5f, 2.5f)
                        lineTo(15.0f, 20.0f)
                        curveToRelative(-1.66f, 0.0f, -3.0f, -1.34f, -3.0f, -3.0f)
                        curveToRelative(0.0f, -1.6f, 1.26f, -2.9f, 2.84f, -2.98f)
                        curveTo(15.4f, 12.83f, 16.6f, 12.0f, 18.0f, 12.0f)
                        curveToRelative(1.76f, 0.0f, 3.2f, 1.3f, 3.45f, 2.99f)
                        curveToRelative(0.02f, 0.0f, 0.03f, -0.01f, 0.05f, -0.01f)
                        curveTo(22.88f, 14.98f, 24.0f, 16.1f, 24.0f, 17.48f)
                        close()
                        moveTo(10.0f, 15.0f)
                        curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                        reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1.0f)
                        verticalLineToRelative(1.44f)
                        curveToRelative(-1.22f, -1.1f, -2.0f, -2.67f, -2.0f, -4.44f)
                        curveToRelative(0.0f, -2.38f, 1.39f, -4.43f, 3.4f, -5.4f)
                        curveTo(9.77f, 6.42f, 10.0f, 6.04f, 10.0f, 5.63f)
                        curveToRelative(0.0f, -0.71f, -0.73f, -1.18f, -1.37f, -0.88f)
                        curveTo(5.89f, 6.03f, 4.0f, 8.79f, 4.0f, 12.0f)
                        curveToRelative(0.0f, 2.4f, 1.06f, 4.54f, 2.73f, 6.0f)
                        horizontalLineTo(5.0f)
                        curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                        reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
                        horizontalLineToRelative(4.0f)
                        curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                        verticalLineTo(15.0f)
                        close()
                        moveTo(19.0f, 6.0f)
                        curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                        reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
                        horizontalLineToRelative(-4.0f)
                        curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                        verticalLineToRelative(4.0f)
                        curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                        reflectiveCurveToRelative(1.0f, -0.45f, 1.0f, -1.0f)
                        verticalLineTo(7.56f)
                        curveToRelative(0.98f, 0.89f, 1.68f, 2.08f, 1.92f, 3.44f)
                        lineToRelative(2.02f, 0.0f)
                        curveToRelative(-0.25f, -1.99f, -1.23f, -3.74f, -2.66f, -5.0f)
                        horizontalLineTo(19.0f)
                        close()
                    }
                }
                return _cloudSync!!
            }

        private var _code: ImageVector? = null
        val Code: ImageVector
            get() {
                if (_code != null) return _code!!
                _code = materialIcon(name = "Rounded.Code") {
                    materialPath {
                        moveTo(8.7f, 15.9f)
                        lineTo(4.8f, 12.0f)
                        lineToRelative(3.9f, -3.9f)
                        curveToRelative(0.39f, -0.39f, 0.39f, -1.01f, 0.0f, -1.4f)
                        curveToRelative(-0.39f, -0.39f, -1.01f, -0.39f, -1.4f, 0.0f)
                        lineToRelative(-4.59f, 4.59f)
                        curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0.0f, 1.41f)
                        lineToRelative(4.59f, 4.6f)
                        curveToRelative(0.39f, 0.39f, 1.01f, 0.39f, 1.4f, 0.0f)
                        curveToRelative(0.39f, -0.39f, 0.39f, -1.01f, 0.0f, -1.4f)
                        close()
                        moveTo(15.3f, 15.9f)
                        lineToRelative(3.9f, -3.9f)
                        lineToRelative(-3.9f, -3.9f)
                        curveToRelative(-0.39f, -0.39f, -0.39f, -1.01f, 0.0f, -1.4f)
                        curveToRelative(0.39f, -0.39f, 1.01f, -0.39f, 1.4f, 0.0f)
                        lineToRelative(4.59f, 4.59f)
                        curveToRelative(0.39f, 0.39f, 0.39f, 1.02f, 0.0f, 1.41f)
                        lineToRelative(-4.59f, 4.6f)
                        curveToRelative(-0.39f, 0.39f, -1.01f, 0.39f, -1.4f, 0.0f)
                        curveToRelative(-0.39f, -0.39f, -0.39f, -1.01f, 0.0f, -1.4f)
                        close()
                    }
                }
                return _code!!
            }

        private var _contentCopy: ImageVector? = null
        val ContentCopy: ImageVector
            get() {
                if (_contentCopy != null) return _contentCopy!!
                _contentCopy = materialIcon(name = "Rounded.ContentCopy") {
                    materialPath {
                        moveTo(15.0f, 20.0f)
                        horizontalLineTo(5.0f)
                        verticalLineTo(7.0f)
                        curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                        horizontalLineToRelative(0.0f)
                        curveTo(3.45f, 6.0f, 3.0f, 6.45f, 3.0f, 7.0f)
                        verticalLineToRelative(13.0f)
                        curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
                        horizontalLineToRelative(10.0f)
                        curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                        verticalLineToRelative(0.0f)
                        curveTo(16.0f, 20.45f, 15.55f, 20.0f, 15.0f, 20.0f)
                        close()
                        moveTo(20.0f, 16.0f)
                        verticalLineTo(4.0f)
                        curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                        horizontalLineTo(9.0f)
                        curveTo(7.9f, 2.0f, 7.0f, 2.9f, 7.0f, 4.0f)
                        verticalLineToRelative(12.0f)
                        curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
                        horizontalLineToRelative(9.0f)
                        curveTo(19.1f, 18.0f, 20.0f, 17.1f, 20.0f, 16.0f)
                        close()
                        moveTo(18.0f, 16.0f)
                        horizontalLineTo(9.0f)
                        verticalLineTo(4.0f)
                        horizontalLineToRelative(9.0f)
                        verticalLineTo(16.0f)
                        close()
                    }
                }
                return _contentCopy!!
            }

        private var _deleteOutline: ImageVector? = null
        val DeleteOutline: ImageVector
            get() {
                if (_deleteOutline != null) return _deleteOutline!!
                _deleteOutline = materialIcon(name = "Rounded.DeleteOutline") {
                    materialPath {
                        moveTo(6.0f, 19.0f)
                        curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
                        horizontalLineToRelative(8.0f)
                        curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
                        lineTo(18.0f, 9.0f)
                        curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                        lineTo(8.0f, 7.0f)
                        curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
                        verticalLineToRelative(10.0f)
                        close()
                        moveTo(9.0f, 9.0f)
                        horizontalLineToRelative(6.0f)
                        curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
                        verticalLineToRelative(8.0f)
                        curveToRelative(0.0f, 0.55f, -0.45f, 1.0f, -1.0f, 1.0f)
                        lineTo(9.0f, 19.0f)
                        curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
                        verticalLineToRelative(-8.0f)
                        curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
                        close()
                        moveTo(15.5f, 4.0f)
                        lineToRelative(-0.71f, -0.71f)
                        curveToRelative(-0.18f, -0.18f, -0.44f, -0.29f, -0.7f, -0.29f)
                        lineTo(9.91f, 3.0f)
                        curveToRelative(-0.26f, 0.0f, -0.52f, 0.11f, -0.7f, 0.29f)
                        lineTo(8.5f, 4.0f)
                        lineTo(6.0f, 4.0f)
                        curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                        reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
                        horizontalLineToRelative(12.0f)
                        curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                        reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
                        horizontalLineToRelative(-2.5f)
                        close()
                    }
                }
                return _deleteOutline!!
            }

        private var _dragHandle: ImageVector? = null
        val DragHandle: ImageVector
            get() {
                if (_dragHandle != null) return _dragHandle!!
                _dragHandle = materialIcon(name = "Rounded.DragHandle") {
                    materialPath {
                        moveTo(19.0f, 9.0f)
                        horizontalLineTo(5.0f)
                        curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                        reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
                        horizontalLineToRelative(14.0f)
                        curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                        reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
                        close()
                        moveTo(5.0f, 15.0f)
                        horizontalLineToRelative(14.0f)
                        curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                        reflectiveCurveToRelative(-0.45f, -1.0f, -1.0f, -1.0f)
                        horizontalLineTo(5.0f)
                        curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                        reflectiveCurveToRelative(0.45f, 1.0f, 1.0f, 1.0f)
                        close()
                    }
                }
                return _dragHandle!!
            }

        private var _emojiEvents: ImageVector? = null
        val EmojiEvents: ImageVector
            get() {
                if (_emojiEvents != null) return _emojiEvents!!
                _emojiEvents = materialIcon(name = "Rounded.EmojiEvents") {
                    materialPath {
                        moveTo(19.0f, 5.0f)
                        horizontalLineToRelative(-2.0f)
                        verticalLineTo(4.0f)
                        curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                        horizontalLineTo(8.0f)
                        curveTo(7.45f, 3.0f, 7.0f, 3.45f, 7.0f, 4.0f)
                        verticalLineToRelative(1.0f)
                        horizontalLineTo(5.0f)
                        curveTo(3.9f, 5.0f, 3.0f, 5.9f, 3.0f, 7.0f)
                        verticalLineToRelative(1.0f)
                        curveToRelative(0.0f, 2.55f, 1.92f, 4.63f, 4.39f, 4.94f)
                        curveToRelative(0.63f, 1.5f, 1.98f, 2.63f, 3.61f, 2.96f)
                        verticalLineTo(19.0f)
                        horizontalLineTo(8.0f)
                        curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                        verticalLineToRelative(0.0f)
                        curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                        horizontalLineToRelative(8.0f)
                        curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                        verticalLineToRelative(0.0f)
                        curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                        horizontalLineToRelative(-3.0f)
                        verticalLineToRelative(-3.1f)
                        curveToRelative(1.63f, -0.33f, 2.98f, -1.46f, 3.61f, -2.96f)
                        curveTo(19.08f, 12.63f, 21.0f, 10.55f, 21.0f, 8.0f)
                        verticalLineTo(7.0f)
                        curveTo(21.0f, 5.9f, 20.1f, 5.0f, 19.0f, 5.0f)
                        close()
                        moveTo(5.0f, 8.0f)
                        verticalLineTo(7.0f)
                        horizontalLineToRelative(2.0f)
                        verticalLineToRelative(3.82f)
                        curveTo(5.84f, 10.4f, 5.0f, 9.3f, 5.0f, 8.0f)
                        close()
                        moveTo(19.0f, 8.0f)
                        curveToRelative(0.0f, 1.3f, -0.84f, 2.4f, -2.0f, 2.82f)
                        verticalLineTo(7.0f)
                        horizontalLineToRelative(2.0f)
                        verticalLineTo(8.0f)
                        close()
                    }
                }
                return _emojiEvents!!
            }

        private var _feedback: ImageVector? = null
        val Feedback: ImageVector
            get() {
                if (_feedback != null) return _feedback!!
                _feedback = materialIcon(name = "Rounded.Feedback") {
                    materialPath {
                        moveTo(20.0f, 2.0f)
                        lineTo(4.01f, 2.0f)
                        curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
                        verticalLineToRelative(18.0f)
                        lineTo(6.0f, 18.0f)
                        horizontalLineToRelative(14.0f)
                        curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
                        lineTo(22.0f, 4.0f)
                        curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                        close()
                        moveTo(13.0f, 14.0f)
                        horizontalLineToRelative(-2.0f)
                        verticalLineToRelative(-2.0f)
                        horizontalLineToRelative(2.0f)
                        verticalLineToRelative(2.0f)
                        close()
                        moveTo(13.0f, 9.0f)
                        curveToRelative(0.0f, 0.55f, -0.45f, 1.0f, -1.0f, 1.0f)
                        reflectiveCurveToRelative(-1.0f, -0.45f, -1.0f, -1.0f)
                        lineTo(11.0f, 7.0f)
                        curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
                        reflectiveCurveToRelative(1.0f, 0.45f, 1.0f, 1.0f)
                        verticalLineToRelative(2.0f)
                        close()
                    }
                }
                return _feedback!!
            }

        private var _fitnessCenter: ImageVector? = null
        val FitnessCenter: ImageVector
            get() {
                if (_fitnessCenter != null) return _fitnessCenter!!
                _fitnessCenter = materialIcon(name = "Rounded.FitnessCenter") {
                    materialPath {
                        moveTo(20.57f, 14.86f)
                        lineToRelative(0.72f, -0.72f)
                        curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0.0f, -1.41f)
                        lineToRelative(-0.02f, -0.02f)
                        curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0.0f)
                        lineTo(17.0f, 15.57f)
                        lineTo(8.43f, 7.0f)
                        lineToRelative(2.86f, -2.86f)
                        curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0.0f, -1.41f)
                        lineToRelative(-0.02f, -0.02f)
                        curveToRelative(-0.39f, -0.39f, -1.02f, -0.39f, -1.41f, 0.0f)
                        lineToRelative(-0.72f, 0.72f)
                        lineToRelative(-0.72f, -0.72f)
                        curveToRelative(-0.39f, -0.39f, -1.03f, -0.39f, -1.42f, 0.0f)
                        lineTo(5.57f, 4.14f)
                        lineToRelative(-0.72f, -0.72f)
                        curveToRelative(-0.39f, -0.39f, -1.04f, -0.39f, -1.43f, 0.0f)
                        curveToRelative(-0.39f, 0.39f, -0.39f, 1.04f, 0.0f, 1.43f)
                        lineToRelative(0.72f, 0.72f)
                        lineTo(2.71f, 7.0f)
                        curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0.0f, 1.41f)
                        lineToRelative(0.72f, 0.72f)
                        lineToRelative(-0.72f, 0.73f)
                        curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0.0f, 1.41f)
                        lineToRelative(0.02f, 0.02f)
                        curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0.0f)
                        lineTo(7.0f, 8.43f)
                        lineTo(15.57f, 17.0f)
                        lineToRelative(-2.86f, 2.86f)
                        curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0.0f, 1.41f)
                        lineToRelative(0.02f, 0.02f)
                        curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0.0f)
                        lineToRelative(0.72f, -0.72f)
                        lineToRelative(0.72f, 0.72f)
                        curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0.0f)
                        lineToRelative(1.43f, -1.43f)
                        lineToRelative(0.72f, 0.72f)
                        curveToRelative(0.39f, 0.39f, 1.04f, 0.39f, 1.43f, 0.0f)
                        curveToRelative(0.39f, -0.39f, 0.39f, -1.04f, 0.0f, -1.43f)
                        lineToRelative(-0.72f, -0.72f)
                        lineTo(21.29f, 17.0f)
                        curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0.0f, -1.41f)
                        lineToRelative(-0.72f, -0.73f)
                        close()
                    }
                }
                return _fitnessCenter!!
            }

        private var _height: ImageVector? = null
        val Height: ImageVector
            get() {
                if (_height != null) return _height!!
                _height = materialIcon(name = "Rounded.Height") {
                    materialPath {
                        moveTo(13.0f, 6.99f)
                        horizontalLineToRelative(1.79f)
                        curveToRelative(0.45f, 0.0f, 0.67f, -0.54f, 0.35f, -0.85f)
                        lineToRelative(-2.79f, -2.78f)
                        curveToRelative(-0.2f, -0.19f, -0.51f, -0.19f, -0.71f, 0.0f)
                        lineTo(8.86f, 6.14f)
                        curveTo(8.54f, 6.45f, 8.76f, 6.99f, 9.21f, 6.99f)
                        horizontalLineTo(11.0f)
                        verticalLineToRelative(10.02f)
                        horizontalLineTo(9.21f)
                        curveToRelative(-0.45f, 0.0f, -0.67f, 0.54f, -0.35f, 0.85f)
                        lineToRelative(2.79f, 2.78f)
                        curveToRelative(0.2f, 0.19f, 0.51f, 0.19f, 0.71f, 0.0f)
                        lineToRelative(2.79f, -2.78f)
                        curveToRelative(0.32f, -0.31f, 0.09f, -0.85f, -0.35f, -0.85f)
                        horizontalLineTo(13.0f)
                        verticalLineTo(6.99f)
                        close()
                    }
                }
                return _height!!
            }

        private var _history: ImageVector? = null
        val History: ImageVector
            get() {
                if (_history != null) return _history!!
                _history = materialIcon(name = "Rounded.History") {
                    materialPath {
                        moveTo(13.26f, 3.0f)
                        curveTo(8.17f, 2.86f, 4.0f, 6.95f, 4.0f, 12.0f)
                        lineTo(2.21f, 12.0f)
                        curveToRelative(-0.45f, 0.0f, -0.67f, 0.54f, -0.35f, 0.85f)
                        lineToRelative(2.79f, 2.8f)
                        curveToRelative(0.2f, 0.2f, 0.51f, 0.2f, 0.71f, 0.0f)
                        lineToRelative(2.79f, -2.8f)
                        curveToRelative(0.31f, -0.31f, 0.09f, -0.85f, -0.36f, -0.85f)
                        lineTo(6.0f, 12.0f)
                        curveToRelative(0.0f, -3.9f, 3.18f, -7.05f, 7.1f, -7.0f)
                        curveToRelative(3.72f, 0.05f, 6.85f, 3.18f, 6.9f, 6.9f)
                        curveToRelative(0.05f, 3.91f, -3.1f, 7.1f, -7.0f, 7.1f)
                        curveToRelative(-1.61f, 0.0f, -3.1f, -0.55f, -4.28f, -1.48f)
                        curveToRelative(-0.4f, -0.31f, -0.96f, -0.28f, -1.32f, 0.08f)
                        curveToRelative(-0.42f, 0.42f, -0.39f, 1.13f, 0.08f, 1.49f)
                        curveTo(9.0f, 20.29f, 10.91f, 21.0f, 13.0f, 21.0f)
                        curveToRelative(5.05f, 0.0f, 9.14f, -4.17f, 9.0f, -9.26f)
                        curveToRelative(-0.13f, -4.69f, -4.05f, -8.61f, -8.74f, -8.74f)
                        close()
                        moveTo(12.75f, 8.0f)
                        curveToRelative(-0.41f, 0.0f, -0.75f, 0.34f, -0.75f, 0.75f)
                        verticalLineToRelative(3.68f)
                        curveToRelative(0.0f, 0.35f, 0.19f, 0.68f, 0.49f, 0.86f)
                        lineToRelative(3.12f, 1.85f)
                        curveToRelative(0.36f, 0.21f, 0.82f, 0.09f, 1.03f, -0.26f)
                        curveToRelative(0.21f, -0.36f, 0.09f, -0.82f, -0.26f, -1.03f)
                        lineToRelative(-2.88f, -1.71f)
                        verticalLineToRelative(-3.4f)
                        curveToRelative(0.0f, -0.4f, -0.34f, -0.74f, -0.75f, -0.74f)
                        close()
                    }
                }
                return _history!!
            }

        private var _pause: ImageVector? = null
        val Pause: ImageVector
            get() {
                if (_pause != null) return _pause!!
                _pause = materialIcon(name = "Rounded.Pause") {
                    materialPath {
                        moveTo(8.0f, 19.0f)
                        curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
                        lineTo(10.0f, 7.0f)
                        curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                        reflectiveCurveToRelative(-2.0f, 0.9f, -2.0f, 2.0f)
                        verticalLineToRelative(10.0f)
                        curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
                        close()
                        moveTo(14.0f, 7.0f)
                        verticalLineToRelative(10.0f)
                        curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
                        reflectiveCurveToRelative(2.0f, -0.9f, 2.0f, -2.0f)
                        lineTo(18.0f, 7.0f)
                        curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                        reflectiveCurveToRelative(-2.0f, 0.9f, -2.0f, 2.0f)
                        close()
                    }
                }
                return _pause!!
            }

        private var _precisionManufacturing: ImageVector? = null
        val PrecisionManufacturing: ImageVector
            get() {
                if (_precisionManufacturing != null) return _precisionManufacturing!!
                _precisionManufacturing = materialIcon(name = "Rounded.PrecisionManufacturing") {
                    materialPath {
                        moveTo(19.93f, 8.35f)
                        lineToRelative(-3.6f, 1.68f)
                        lineTo(14.0f, 7.7f)
                        verticalLineTo(6.3f)
                        lineToRelative(2.33f, -2.33f)
                        lineToRelative(3.6f, 1.68f)
                        curveToRelative(0.38f, 0.18f, 0.82f, 0.01f, 1.0f, -0.36f)
                        curveToRelative(0.18f, -0.38f, 0.01f, -0.82f, -0.36f, -1.0f)
                        lineToRelative(-3.92f, -1.83f)
                        curveToRelative(-0.38f, -0.18f, -0.83f, -0.1f, -1.13f, 0.2f)
                        lineTo(13.78f, 4.4f)
                        curveTo(13.6f, 4.16f, 13.32f, 4.0f, 13.0f, 4.0f)
                        curveToRelative(-0.55f, 0.0f, -1.0f, 0.45f, -1.0f, 1.0f)
                        verticalLineToRelative(1.0f)
                        horizontalLineTo(8.82f)
                        curveTo(8.34f, 4.66f, 6.96f, 3.75f, 5.4f, 4.06f)
                        curveTo(4.23f, 4.29f, 3.27f, 5.25f, 3.05f, 6.42f)
                        curveTo(2.8f, 7.76f, 3.45f, 8.96f, 4.48f, 9.58f)
                        lineTo(7.08f, 18.0f)
                        horizontalLineTo(5.5f)
                        curveTo(4.67f, 18.0f, 4.0f, 18.67f, 4.0f, 19.5f)
                        verticalLineToRelative(0.0f)
                        curveTo(4.0f, 20.33f, 4.67f, 21.0f, 5.5f, 21.0f)
                        horizontalLineToRelative(10.0f)
                        curveToRelative(0.83f, 0.0f, 1.5f, -0.67f, 1.5f, -1.5f)
                        verticalLineToRelative(0.0f)
                        curveToRelative(0.0f, -0.83f, -0.67f, -1.5f, -1.5f, -1.5f)
                        horizontalLineToRelative(-2.12f)
                        lineTo(8.41f, 8.77f)
                        curveTo(8.58f, 8.53f, 8.72f, 8.28f, 8.82f, 8.0f)
                        horizontalLineTo(12.0f)
                        verticalLineToRelative(1.0f)
                        curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                        curveToRelative(0.32f, 0.0f, 0.6f, -0.16f, 0.78f, -0.4f)
                        lineToRelative(1.74f, 1.74f)
                        curveToRelative(0.3f, 0.3f, 0.75f, 0.38f, 1.13f, 0.2f)
                        lineToRelative(3.92f, -1.83f)
                        curveToRelative(0.38f, -0.18f, 0.54f, -0.62f, 0.36f, -1.0f)
                        curveTo(20.75f, 8.34f, 20.31f, 8.17f, 19.93f, 8.35f)
                        close()
                        moveTo(6.0f, 8.0f)
                        curveTo(5.45f, 8.0f, 5.0f, 7.55f, 5.0f, 7.0f)
                        curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
                        reflectiveCurveToRelative(1.0f, 0.45f, 1.0f, 1.0f)
                        curveTo(7.0f, 7.55f, 6.55f, 8.0f, 6.0f, 8.0f)
                        close()
                    }
                }
                return _precisionManufacturing!!
            }

        private var _privacyTip: ImageVector? = null
        val PrivacyTip: ImageVector
            get() {
                if (_privacyTip != null) return _privacyTip!!
                _privacyTip = materialIcon(name = "Rounded.PrivacyTip") {
                    materialPath {
                        moveTo(4.19f, 4.47f)
                        curveTo(3.47f, 4.79f, 3.0f, 5.51f, 3.0f, 6.3f)
                        verticalLineTo(11.0f)
                        curveToRelative(0.0f, 5.55f, 3.84f, 10.74f, 9.0f, 12.0f)
                        curveToRelative(5.16f, -1.26f, 9.0f, -6.45f, 9.0f, -12.0f)
                        verticalLineTo(6.3f)
                        curveToRelative(0.0f, -0.79f, -0.47f, -1.51f, -1.19f, -1.83f)
                        lineToRelative(-7.0f, -3.11f)
                        curveToRelative(-0.52f, -0.23f, -1.11f, -0.23f, -1.62f, 0.0f)
                        lineTo(4.19f, 4.47f)
                        close()
                        moveTo(12.0f, 7.0f)
                        lineTo(12.0f, 7.0f)
                        curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
                        verticalLineToRelative(0.0f)
                        curveToRelative(0.0f, 0.55f, -0.45f, 1.0f, -1.0f, 1.0f)
                        horizontalLineToRelative(0.0f)
                        curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
                        verticalLineToRelative(0.0f)
                        curveTo(11.0f, 7.45f, 11.45f, 7.0f, 12.0f, 7.0f)
                        close()
                        moveTo(12.0f, 11.0f)
                        lineTo(12.0f, 11.0f)
                        curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
                        verticalLineToRelative(4.0f)
                        curveToRelative(0.0f, 0.55f, -0.45f, 1.0f, -1.0f, 1.0f)
                        horizontalLineToRelative(0.0f)
                        curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
                        verticalLineToRelative(-4.0f)
                        curveTo(11.0f, 11.45f, 11.45f, 11.0f, 12.0f, 11.0f)
                        close()
                    }
                }
                return _privacyTip!!
            }

        private var _queryStats: ImageVector? = null
        val QueryStats: ImageVector
            get() {
                if (_queryStats != null) return _queryStats!!
                _queryStats = materialIcon(name = "Rounded.QueryStats") {
                    materialPath {
                        moveTo(19.88f, 18.47f)
                        curveToRelative(0.48f, -0.77f, 0.75f, -1.67f, 0.69f, -2.66f)
                        curveToRelative(-0.13f, -2.15f, -1.84f, -3.97f, -3.97f, -4.2f)
                        curveToRelative(-2.72f, -0.3f, -5.02f, 1.81f, -5.02f, 4.47f)
                        curveToRelative(0.0f, 2.49f, 2.01f, 4.5f, 4.49f, 4.5f)
                        curveToRelative(0.88f, 0.0f, 1.7f, -0.26f, 2.39f, -0.7f)
                        lineToRelative(2.41f, 2.41f)
                        curveToRelative(0.39f, 0.39f, 1.03f, 0.39f, 1.42f, 0.0f)
                        verticalLineToRelative(0.0f)
                        curveToRelative(0.39f, -0.39f, 0.39f, -1.03f, 0.0f, -1.42f)
                        lineTo(19.88f, 18.47f)
                        close()
                        moveTo(16.08f, 18.58f)
                        curveToRelative(-1.38f, 0.0f, -2.5f, -1.12f, -2.5f, -2.5f)
                        curveToRelative(0.0f, -1.38f, 1.12f, -2.5f, 2.5f, -2.5f)
                        reflectiveCurveToRelative(2.5f, 1.12f, 2.5f, 2.5f)
                        curveTo(18.58f, 17.46f, 17.46f, 18.58f, 16.08f, 18.58f)
                        close()
                        moveTo(15.72f, 10.08f)
                        curveToRelative(-0.74f, 0.02f, -1.45f, 0.18f, -2.1f, 0.45f)
                        lineToRelative(-0.55f, -0.83f)
                        lineToRelative(-3.08f, 5.01f)
                        curveToRelative(-0.36f, 0.58f, -1.17f, 0.64f, -1.61f, 0.13f)
                        lineToRelative(-2.12f, -2.47f)
                        lineToRelative(-3.06f, 4.9f)
                        curveToRelative(-0.31f, 0.49f, -0.97f, 0.62f, -1.44f, 0.28f)
                        lineToRelative(0.0f, 0.0f)
                        curveToRelative(-0.42f, -0.31f, -0.54f, -0.89f, -0.26f, -1.34f)
                        lineToRelative(3.78f, -6.05f)
                        curveToRelative(0.36f, -0.57f, 1.17f, -0.63f, 1.61f, -0.12f)
                        lineTo(9.0f, 12.5f)
                        lineToRelative(3.18f, -5.17f)
                        curveToRelative(0.38f, -0.62f, 1.28f, -0.64f, 1.68f, -0.03f)
                        lineTo(15.72f, 10.08f)
                        close()
                        moveTo(18.31f, 10.58f)
                        curveToRelative(-0.64f, -0.28f, -1.33f, -0.45f, -2.05f, -0.49f)
                        lineTo(20.8f, 2.9f)
                        curveToRelative(0.31f, -0.49f, 0.97f, -0.61f, 1.43f, -0.27f)
                        lineToRelative(0.0f, 0.0f)
                        curveToRelative(0.43f, 0.31f, 0.54f, 0.9f, 0.26f, 1.34f)
                        lineTo(18.31f, 10.58f)
                        close()
                    }
                }
                return _queryStats!!
            }

        private var _remove: ImageVector? = null
        val Remove: ImageVector
            get() {
                if (_remove != null) return _remove!!
                _remove = materialIcon(name = "Rounded.Remove") {
                    materialPath {
                        moveTo(18.0f, 13.0f)
                        horizontalLineTo(6.0f)
                        curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
                        reflectiveCurveToRelative(0.45f, -1.0f, 1.0f, -1.0f)
                        horizontalLineToRelative(12.0f)
                        curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
                        reflectiveCurveToRelative(-0.45f, 1.0f, -1.0f, 1.0f)
                        close()
                    }
                }
                return _remove!!
            }

        private var _security: ImageVector? = null
        val Security: ImageVector
            get() {
                if (_security != null) return _security!!
                _security = materialIcon(name = "Rounded.Security") {
                    materialPath {
                        moveTo(11.19f, 1.36f)
                        lineToRelative(-7.0f, 3.11f)
                        curveTo(3.47f, 4.79f, 3.0f, 5.51f, 3.0f, 6.3f)
                        verticalLineTo(11.0f)
                        curveToRelative(0.0f, 5.55f, 3.84f, 10.74f, 9.0f, 12.0f)
                        curveToRelative(5.16f, -1.26f, 9.0f, -6.45f, 9.0f, -12.0f)
                        verticalLineTo(6.3f)
                        curveToRelative(0.0f, -0.79f, -0.47f, -1.51f, -1.19f, -1.83f)
                        lineToRelative(-7.0f, -3.11f)
                        curveToRelative(-0.51f, -0.23f, -1.11f, -0.23f, -1.62f, 0.0f)
                        close()
                        moveTo(12.0f, 11.99f)
                        horizontalLineToRelative(7.0f)
                        curveToRelative(-0.53f, 4.12f, -3.28f, 7.79f, -7.0f, 8.94f)
                        verticalLineTo(12.0f)
                        horizontalLineTo(5.0f)
                        verticalLineTo(6.3f)
                        lineToRelative(7.0f, -3.11f)
                        verticalLineToRelative(8.8f)
                        close()
                    }
                }
                return _security!!
            }

        private var _sportsGymnastics: ImageVector? = null
        val SportsGymnastics: ImageVector
            get() {
                if (_sportsGymnastics != null) return _sportsGymnastics!!
                _sportsGymnastics = materialIcon(name = "Rounded.SportsGymnastics") {
                    materialPath {
                        moveTo(4.0f, 6.0f)
                        curveToRelative(0.0f, -1.1f, 0.9f, -2.0f, 2.0f, -2.0f)
                        reflectiveCurveToRelative(2.0f, 0.9f, 2.0f, 2.0f)
                        reflectiveCurveTo(7.1f, 8.0f, 6.0f, 8.0f)
                        reflectiveCurveTo(4.0f, 7.1f, 4.0f, 6.0f)
                        close()
                        moveTo(13.0f, 22.0f)
                        curveToRelative(-0.56f, 0.0f, -1.02f, -0.44f, -1.05f, -1.0f)
                        lineToRelative(-0.45f, -9.0f)
                        lineTo(8.0f, 11.0f)
                        horizontalLineTo(2.0f)
                        curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
                        reflectiveCurveToRelative(0.45f, -1.0f, 1.0f, -1.0f)
                        horizontalLineToRelative(5.0f)
                        lineToRelative(6.26f, -4.47f)
                        curveToRelative(0.42f, -0.3f, 1.0f, -0.23f, 1.34f, 0.16f)
                        curveToRelative(0.38f, 0.45f, 0.3f, 1.12f, -0.18f, 1.46f)
                        lineTo(11.14f, 8.5f)
                        horizontalLineTo(14.0f)
                        lineToRelative(7.09f, -4.09f)
                        curveToRelative(0.41f, -0.24f, 0.93f, -0.15f, 1.24f, 0.21f)
                        curveToRelative(0.36f, 0.43f, 0.3f, 1.07f, -0.14f, 1.41f)
                        lineTo(14.5f, 12.0f)
                        lineToRelative(-0.45f, 9.0f)
                        curveTo(14.02f, 21.56f, 13.56f, 22.0f, 13.0f, 22.0f)
                        close()
                    }
                }
                return _sportsGymnastics!!
            }

        private var _stop: ImageVector? = null
        val Stop: ImageVector
            get() {
                if (_stop != null) return _stop!!
                _stop = materialIcon(name = "Rounded.Stop") {
                    materialPath {
                        moveTo(8.0f, 6.0f)
                        horizontalLineToRelative(8.0f)
                        curveToRelative(1.1f, 0.0f, 2.0f, 0.9f, 2.0f, 2.0f)
                        verticalLineToRelative(8.0f)
                        curveToRelative(0.0f, 1.1f, -0.9f, 2.0f, -2.0f, 2.0f)
                        horizontalLineTo(8.0f)
                        curveToRelative(-1.1f, 0.0f, -2.0f, -0.9f, -2.0f, -2.0f)
                        verticalLineTo(8.0f)
                        curveToRelative(0.0f, -1.1f, 0.9f, -2.0f, 2.0f, -2.0f)
                        close()
                    }
                }
                return _stop!!
            }

        private var _systemUpdate: ImageVector? = null
        val SystemUpdate: ImageVector
            get() {
                if (_systemUpdate != null) return _systemUpdate!!
                _systemUpdate = materialIcon(name = "Rounded.SystemUpdate") {
                    materialPath {
                        moveTo(17.0f, 1.01f)
                        lineTo(7.0f, 1.0f)
                        curveToRelative(-1.1f, 0.0f, -2.0f, 0.9f, -2.0f, 2.0f)
                        verticalLineToRelative(18.0f)
                        curveToRelative(0.0f, 1.1f, 0.9f, 2.0f, 2.0f, 2.0f)
                        horizontalLineToRelative(10.0f)
                        curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
                        lineTo(19.0f, 3.0f)
                        curveToRelative(0.0f, -1.1f, -0.9f, -1.99f, -2.0f, -1.99f)
                        close()
                        moveTo(17.0f, 19.0f)
                        lineTo(7.0f, 19.0f)
                        lineTo(7.0f, 5.0f)
                        horizontalLineToRelative(10.0f)
                        verticalLineToRelative(14.0f)
                        close()
                        moveTo(14.79f, 13.0f)
                        lineTo(13.0f, 13.0f)
                        lineTo(13.0f, 9.0f)
                        curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                        reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1.0f)
                        verticalLineToRelative(4.0f)
                        lineTo(9.21f, 13.0f)
                        curveToRelative(-0.45f, 0.0f, -0.67f, 0.54f, -0.35f, 0.85f)
                        lineToRelative(2.79f, 2.79f)
                        curveToRelative(0.2f, 0.2f, 0.51f, 0.2f, 0.71f, 0.0f)
                        lineToRelative(2.79f, -2.79f)
                        curveToRelative(0.31f, -0.31f, 0.09f, -0.85f, -0.36f, -0.85f)
                        close()
                    }
                }
                return _systemUpdate!!
            }

        private var _timer: ImageVector? = null
        val Timer: ImageVector
            get() {
                if (_timer != null) return _timer!!
                _timer = materialIcon(name = "Rounded.Timer") {
                    materialPath {
                        moveTo(10.0f, 3.0f)
                        horizontalLineToRelative(4.0f)
                        curveToRelative(0.55f, 0.0f, 1.0f, -0.45f, 1.0f, -1.0f)
                        curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                        horizontalLineToRelative(-4.0f)
                        curveTo(9.45f, 1.0f, 9.0f, 1.45f, 9.0f, 2.0f)
                        curveTo(9.0f, 2.55f, 9.45f, 3.0f, 10.0f, 3.0f)
                        close()
                    }
                    materialPath {
                        moveTo(19.03f, 7.39f)
                        lineToRelative(0.75f, -0.75f)
                        curveToRelative(0.38f, -0.38f, 0.39f, -1.01f, 0.0f, -1.4f)
                        curveToRelative(0.0f, 0.0f, -0.01f, -0.01f, -0.01f, -0.01f)
                        curveToRelative(-0.39f, -0.39f, -1.01f, -0.38f, -1.4f, 0.0f)
                        lineToRelative(-0.75f, 0.75f)
                        curveTo(16.07f, 4.74f, 14.12f, 4.0f, 12.0f, 4.0f)
                        curveToRelative(-4.8f, 0.0f, -8.88f, 3.96f, -9.0f, 8.76f)
                        curveTo(2.87f, 17.84f, 6.94f, 22.0f, 12.0f, 22.0f)
                        curveToRelative(4.98f, 0.0f, 9.0f, -4.03f, 9.0f, -9.0f)
                        curveTo(21.0f, 10.88f, 20.26f, 8.93f, 19.03f, 7.39f)
                        close()
                        moveTo(13.0f, 13.0f)
                        curveToRelative(0.0f, 0.55f, -0.45f, 1.0f, -1.0f, 1.0f)
                        reflectiveCurveToRelative(-1.0f, -0.45f, -1.0f, -1.0f)
                        verticalLineTo(9.0f)
                        curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
                        reflectiveCurveToRelative(1.0f, 0.45f, 1.0f, 1.0f)
                        verticalLineTo(13.0f)
                        close()
                    }
                }
                return _timer!!
            }

        private var _today: ImageVector? = null
        val Today: ImageVector
            get() {
                if (_today != null) return _today!!
                _today = materialIcon(name = "Rounded.Today") {
                    materialPath {
                        moveTo(19.0f, 3.0f)
                        horizontalLineToRelative(-1.0f)
                        lineTo(18.0f, 2.0f)
                        curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                        reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1.0f)
                        verticalLineToRelative(1.0f)
                        lineTo(8.0f, 3.0f)
                        lineTo(8.0f, 2.0f)
                        curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                        reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1.0f)
                        verticalLineToRelative(1.0f)
                        lineTo(5.0f, 3.0f)
                        curveToRelative(-1.11f, 0.0f, -1.99f, 0.9f, -1.99f, 2.0f)
                        lineTo(3.0f, 19.0f)
                        curveToRelative(0.0f, 1.1f, 0.89f, 2.0f, 2.0f, 2.0f)
                        horizontalLineToRelative(14.0f)
                        curveToRelative(1.1f, 0.0f, 2.0f, -0.9f, 2.0f, -2.0f)
                        lineTo(21.0f, 5.0f)
                        curveToRelative(0.0f, -1.1f, -0.9f, -2.0f, -2.0f, -2.0f)
                        close()
                        moveTo(18.0f, 19.0f)
                        lineTo(6.0f, 19.0f)
                        curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
                        lineTo(5.0f, 8.0f)
                        horizontalLineToRelative(14.0f)
                        verticalLineToRelative(10.0f)
                        curveToRelative(0.0f, 0.55f, -0.45f, 1.0f, -1.0f, 1.0f)
                        close()
                        moveTo(8.0f, 10.0f)
                        horizontalLineToRelative(3.0f)
                        curveToRelative(0.55f, 0.0f, 1.0f, 0.45f, 1.0f, 1.0f)
                        verticalLineToRelative(3.0f)
                        curveToRelative(0.0f, 0.55f, -0.45f, 1.0f, -1.0f, 1.0f)
                        lineTo(8.0f, 15.0f)
                        curveToRelative(-0.55f, 0.0f, -1.0f, -0.45f, -1.0f, -1.0f)
                        verticalLineToRelative(-3.0f)
                        curveToRelative(0.0f, -0.55f, 0.45f, -1.0f, 1.0f, -1.0f)
                        close()
                    }
                }
                return _today!!
            }

        private var _visibility: ImageVector? = null
        val Visibility: ImageVector
            get() {
                if (_visibility != null) return _visibility!!
                _visibility = materialIcon(name = "Rounded.Visibility") {
                    materialPath {
                        moveTo(12.0f, 4.0f)
                        curveTo(7.0f, 4.0f, 2.73f, 7.11f, 1.0f, 11.5f)
                        curveTo(2.73f, 15.89f, 7.0f, 19.0f, 12.0f, 19.0f)
                        reflectiveCurveToRelative(9.27f, -3.11f, 11.0f, -7.5f)
                        curveTo(21.27f, 7.11f, 17.0f, 4.0f, 12.0f, 4.0f)
                        close()
                        moveTo(12.0f, 16.5f)
                        curveToRelative(-2.76f, 0.0f, -5.0f, -2.24f, -5.0f, -5.0f)
                        reflectiveCurveToRelative(2.24f, -5.0f, 5.0f, -5.0f)
                        reflectiveCurveToRelative(5.0f, 2.24f, 5.0f, 5.0f)
                        reflectiveCurveToRelative(-2.24f, 5.0f, -5.0f, 5.0f)
                        close()
                        moveTo(12.0f, 8.5f)
                        curveToRelative(-1.66f, 0.0f, -3.0f, 1.34f, -3.0f, 3.0f)
                        reflectiveCurveToRelative(1.34f, 3.0f, 3.0f, 3.0f)
                        reflectiveCurveToRelative(3.0f, -1.34f, 3.0f, -3.0f)
                        reflectiveCurveToRelative(-1.34f, -3.0f, -3.0f, -3.0f)
                        close()
                    }
                }
                return _visibility!!
            }

        private var _visibilityOff: ImageVector? = null
        val VisibilityOff: ImageVector
            get() {
                if (_visibilityOff != null) return _visibilityOff!!
                _visibilityOff = materialIcon(name = "Rounded.VisibilityOff") {
                    materialPath {
                        moveTo(12.0f, 6.5f)
                        curveToRelative(2.76f, 0.0f, 5.0f, 2.24f, 5.0f, 5.0f)
                        curveToRelative(0.0f, 0.51f, -0.1f, 1.0f, -0.24f, 1.46f)
                        lineToRelative(3.06f, 3.06f)
                        curveToRelative(1.39f, -1.23f, 2.49f, -2.77f, 3.18f, -4.53f)
                        curveTo(21.27f, 7.11f, 17.0f, 4.0f, 12.0f, 4.0f)
                        curveToRelative(-1.27f, 0.0f, -2.49f, 0.2f, -3.64f, 0.57f)
                        lineToRelative(2.17f, 2.17f)
                        curveToRelative(0.47f, -0.14f, 0.96f, -0.24f, 1.47f, -0.24f)
                        close()
                        moveTo(2.71f, 3.16f)
                        curveToRelative(-0.39f, 0.39f, -0.39f, 1.02f, 0.0f, 1.41f)
                        lineToRelative(1.97f, 1.97f)
                        curveTo(3.06f, 7.83f, 1.77f, 9.53f, 1.0f, 11.5f)
                        curveTo(2.73f, 15.89f, 7.0f, 19.0f, 12.0f, 19.0f)
                        curveToRelative(1.52f, 0.0f, 2.97f, -0.3f, 4.31f, -0.82f)
                        lineToRelative(2.72f, 2.72f)
                        curveToRelative(0.39f, 0.39f, 1.02f, 0.39f, 1.41f, 0.0f)
                        curveToRelative(0.39f, -0.39f, 0.39f, -1.02f, 0.0f, -1.41f)
                        lineTo(4.13f, 3.16f)
                        curveToRelative(-0.39f, -0.39f, -1.03f, -0.39f, -1.42f, 0.0f)
                        close()
                        moveTo(12.0f, 16.5f)
                        curveToRelative(-2.76f, 0.0f, -5.0f, -2.24f, -5.0f, -5.0f)
                        curveToRelative(0.0f, -0.77f, 0.18f, -1.5f, 0.49f, -2.14f)
                        lineToRelative(1.57f, 1.57f)
                        curveToRelative(-0.03f, 0.18f, -0.06f, 0.37f, -0.06f, 0.57f)
                        curveToRelative(0.0f, 1.66f, 1.34f, 3.0f, 3.0f, 3.0f)
                        curveToRelative(0.2f, 0.0f, 0.38f, -0.03f, 0.57f, -0.07f)
                        lineTo(14.14f, 16.0f)
                        curveToRelative(-0.65f, 0.32f, -1.37f, 0.5f, -2.14f, 0.5f)
                        close()
                        moveTo(14.97f, 11.17f)
                        curveToRelative(-0.15f, -1.4f, -1.25f, -2.49f, -2.64f, -2.64f)
                        lineToRelative(2.64f, 2.64f)
                        close()
                    }
                }
                return _visibilityOff!!
            }

        private var _warningAmber: ImageVector? = null
        val WarningAmber: ImageVector
            get() {
                if (_warningAmber != null) return _warningAmber!!
                _warningAmber = materialIcon(name = "Rounded.WarningAmber") {
                    materialPath {
                        moveTo(12.0f, 5.99f)
                        lineTo(19.53f, 19.0f)
                        lineTo(4.47f, 19.0f)
                        lineTo(12.0f, 5.99f)
                        moveTo(2.74f, 18.0f)
                        curveToRelative(-0.77f, 1.33f, 0.19f, 3.0f, 1.73f, 3.0f)
                        horizontalLineToRelative(15.06f)
                        curveToRelative(1.54f, 0.0f, 2.5f, -1.67f, 1.73f, -3.0f)
                        lineTo(13.73f, 4.99f)
                        curveToRelative(-0.77f, -1.33f, -2.69f, -1.33f, -3.46f, 0.0f)
                        lineTo(2.74f, 18.0f)
                        close()
                        moveTo(11.0f, 11.0f)
                        verticalLineToRelative(2.0f)
                        curveToRelative(0.0f, 0.55f, 0.45f, 1.0f, 1.0f, 1.0f)
                        reflectiveCurveToRelative(1.0f, -0.45f, 1.0f, -1.0f)
                        verticalLineToRelative(-2.0f)
                        curveToRelative(0.0f, -0.55f, -0.45f, -1.0f, -1.0f, -1.0f)
                        reflectiveCurveToRelative(-1.0f, 0.45f, -1.0f, 1.0f)
                        close()
                        moveTo(11.0f, 16.0f)
                        horizontalLineToRelative(2.0f)
                        verticalLineToRelative(2.0f)
                        horizontalLineToRelative(-2.0f)
                        close()
                    }
                }
                return _warningAmber!!
            }

    }

}