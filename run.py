#!/usr/bin/env python3
"""
Build script for Echoes Between Notifications Android game.
This script provides convenient wrappers for common Gradle commands.
"""

import subprocess
import sys
import os

def run_gradle(command: str, *args) -> int:
    """Run a Gradle command with optional arguments.

    Args:
        command: The Gradle command to execute (e.g., 'assembleDebug', 'test').
        *args: Additional arguments to pass to the Gradle command.

    Returns:
        The exit code from the Gradle process.
    """
    gradle_wrapper = "gradlew.bat" if sys.platform == "win32" else "./gradlew"
    
    # Change to project directory
    script_dir = os.path.dirname(os.path.abspath(__file__))
    os.chdir(script_dir)
    
    full_command = [gradle_wrapper, command] + list(args)
    print(f"Running: {' '.join(full_command)}")
    
    return subprocess.call(full_command, shell=(sys.platform == "win32"))


def main():
    """Parse command-line arguments and execute the corresponding Gradle task.

    Returns:
        The exit code: 0 for success or help display, 1 for unknown commands,
        or the Gradle process exit code.
    """
    if len(sys.argv) < 2:
        print("""
Echoes Between Notifications - Build Script

Usage: python run.py <command>

Commands:
    build       - Build the debug APK
    release     - Build the release APK
    test        - Run unit tests
    lint        - Run Android lint checks
    clean       - Clean the build directory
    install     - Build and install debug APK to connected device
    
Examples:
    python run.py build
    python run.py test
    python run.py install
        """)
        return 0
    
    command = sys.argv[1].lower()
    extra_args = sys.argv[2:] if len(sys.argv) > 2 else []
    
    if command == "build":
        return run_gradle("assembleDebug", "--stacktrace", *extra_args)
    elif command == "release":
        return run_gradle("assembleRelease", "--stacktrace", *extra_args)
    elif command == "test":
        return run_gradle("test", "--stacktrace", *extra_args)
    elif command == "lint":
        return run_gradle("lint", "--stacktrace", *extra_args)
    elif command == "clean":
        return run_gradle("clean", *extra_args)
    elif command == "install":
        return run_gradle("installDebug", "--stacktrace", *extra_args)
    else:
        print(f"Unknown command: {command}")
        return 1


if __name__ == "__main__":
    sys.exit(main())
