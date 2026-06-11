package org.maya.forms.data

import platform.Foundation.NSUUID

actual fun generateId(): String = NSUUID().UUIDString()