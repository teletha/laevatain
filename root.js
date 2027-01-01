const root = {
	"docs": [],
	"modules": [],
	"packages": [
		"laevatain.preference",
		"laevatain.composite",
		"laevatain",
		"laevatain.task",
		"laevatain.action",
		"laevatain.action.ui",
		"laevatain.api",
		"laevatain.component",
		"laevatain.util"
	],
	"types": [
		{
			"name": "Preferences",
			"packageName": "laevatain.preference",
			"type": "AbstractClass"
		},
		{
			"name": "Preferences.ComparablePreference",
			"packageName": "laevatain.preference",
			"type": "Class"
		},
		{
			"name": "Preferences.DoublePreference",
			"packageName": "laevatain.preference",
			"type": "Class"
		},
		{
			"name": "Preferences.LongPreference",
			"packageName": "laevatain.preference",
			"type": "Class"
		},
		{
			"name": "Preferences.IntPreference",
			"packageName": "laevatain.preference",
			"type": "Class"
		},
		{
			"name": "Preferences.Preference",
			"packageName": "laevatain.preference",
			"type": "Class"
		},
		{
			"name": "GcSettings",
			"packageName": "laevatain.preference",
			"type": "Class"
		},
		{
			"name": "ActivityWorkspaceSettings",
			"packageName": "laevatain.preference",
			"type": "Class"
		},
		{
			"name": "Icons",
			"packageName": "laevatain.preference",
			"type": "Class"
		},
		{
			"name": "Theme",
			"packageName": "laevatain.preference",
			"type": "Class"
		},
		{
			"name": "Theme.Key",
			"packageName": "laevatain.preference",
			"type": "Class"
		},
		{
			"name": "Theme.Preview",
			"packageName": "laevatain.preference",
			"type": "Record"
		},
		{
			"name": "Theme.ThemeInfo",
			"packageName": "laevatain.preference",
			"type": "Record"
		},
		{
			"name": "ThemeSettings",
			"packageName": "laevatain.preference",
			"type": "Class"
		},
		{
			"name": "Labeled",
			"packageName": "laevatain.preference",
			"type": "Functional"
		},
		{
			"name": "ARXSettingsPane",
			"packageName": "laevatain.composite",
			"type": "Class"
		},
		{
			"name": "ARXSettingsPane.Section",
			"packageName": "laevatain.composite",
			"type": "Class"
		},
		{
			"name": "ARXSettingsPane.Block",
			"packageName": "laevatain.composite",
			"type": "Class"
		},
		{
			"name": "ARXSettingsPane.Card",
			"packageName": "laevatain.composite",
			"type": "Class"
		},
		{
			"name": "ARXSettingsPane.Row",
			"packageName": "laevatain.composite",
			"type": "Class"
		},
		{
			"name": "ARXSettingsPane.Text",
			"packageName": "laevatain.composite",
			"type": "Record"
		},
		{
			"name": "ARXNavList",
			"packageName": "laevatain.composite",
			"type": "Class"
		},
		{
			"name": "ARXNavList.Row",
			"packageName": "laevatain.composite",
			"type": "Class"
		},
		{
			"name": "ARXSectionHeader",
			"packageName": "laevatain.composite",
			"type": "Class"
		},
		{
			"name": "ARXActivityBar",
			"packageName": "laevatain.composite",
			"type": "Class"
		},
		{
			"name": "ARXActivityBar.Item",
			"packageName": "laevatain.composite",
			"type": "Class"
		},
		{
			"name": "PreferenceControls",
			"packageName": "laevatain.composite",
			"type": "Class"
		},
		{
			"name": "ARXActivityWorkspace",
			"packageName": "laevatain.composite",
			"type": "Class"
		},
		{
			"name": "ARXSectionListPanel",
			"packageName": "laevatain.composite",
			"type": "Class"
		},
		{
			"name": "ARXTextBinding",
			"packageName": "laevatain",
			"type": "Class"
		},
		{
			"name": "TaskRegistry",
			"packageName": "laevatain.task",
			"type": "Class"
		},
		{
			"name": "VirtualThreadPool",
			"packageName": "laevatain.task",
			"type": "Class"
		},
		{
			"name": "TaskContext",
			"packageName": "laevatain.task",
			"type": "Interface"
		},
		{
			"name": "TaskState",
			"packageName": "laevatain.task",
			"type": "Enum"
		},
		{
			"name": "TaskGroup",
			"packageName": "laevatain.task",
			"type": "Class"
		},
		{
			"name": "Task",
			"packageName": "laevatain.task",
			"type": "Class"
		},
		{
			"name": "Task.Subscription",
			"packageName": "laevatain.task",
			"type": "Functional"
		},
		{
			"name": "Task.VoidBody",
			"packageName": "laevatain.task",
			"type": "Functional"
		},
		{
			"name": "Task.Body",
			"packageName": "laevatain.task",
			"type": "Functional"
		},
		{
			"name": "TaskProgress",
			"packageName": "laevatain.task",
			"type": "Record"
		},
		{
			"name": "ActionBindings",
			"packageName": "laevatain.action",
			"type": "Class"
		},
		{
			"name": "ActionScope",
			"packageName": "laevatain.action",
			"type": "Functional"
		},
		{
			"name": "ActionPresentation",
			"packageName": "laevatain.action",
			"type": "Class"
		},
		{
			"name": "ShortcutSettings",
			"packageName": "laevatain.action",
			"type": "Class"
		},
		{
			"name": "ShortcutSettings.Conflict",
			"packageName": "laevatain.action",
			"type": "Record"
		},
		{
			"name": "ActionDefinition",
			"packageName": "laevatain.action",
			"type": "Interface"
		},
		{
			"name": "ActionRegistry",
			"packageName": "laevatain.action",
			"type": "Class"
		},
		{
			"name": "ShortcutPanel",
			"packageName": "laevatain.action.ui",
			"type": "Class"
		},
		{
			"name": "TextHelper",
			"packageName": "laevatain.api",
			"type": "Interface"
		},
		{
			"name": "SizeHelper",
			"packageName": "laevatain.api",
			"type": "Interface"
		},
		{
			"name": "LabelHelper",
			"packageName": "laevatain.api",
			"type": "Interface"
		},
		{
			"name": "ContainerHelper",
			"packageName": "laevatain.api",
			"type": "Interface"
		},
		{
			"name": "ContextMenuHelper",
			"packageName": "laevatain.api",
			"type": "Interface"
		},
		{
			"name": "ContextMenuHelper.Definition",
			"packageName": "laevatain.api",
			"type": "Class"
		},
		{
			"name": "ContextMenuHelper.MenuSet",
			"packageName": "laevatain.api",
			"type": "Class"
		},
		{
			"name": "LiveTextHelper",
			"packageName": "laevatain.api",
			"type": "Functional"
		},
		{
			"name": "KeyBindingHelper",
			"packageName": "laevatain.api",
			"type": "Interface"
		},
		{
			"name": "ComponentHelper",
			"packageName": "laevatain.api",
			"type": "Interface"
		},
		{
			"name": "StyleHelper",
			"packageName": "laevatain.api",
			"type": "Interface"
		},
		{
			"name": "ActionHelper",
			"packageName": "laevatain.api",
			"type": "Interface"
		},
		{
			"name": "ButtonHelper",
			"packageName": "laevatain.api",
			"type": "Interface"
		},
		{
			"name": "InteractionHelper",
			"packageName": "laevatain.api",
			"type": "Interface"
		},
		{
			"name": "LayoutHelper",
			"packageName": "laevatain.api",
			"type": "Interface"
		},
		{
			"name": "DisableHelper",
			"packageName": "laevatain.api",
			"type": "Interface"
		},
		{
			"name": "ARXTable",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXFlexPanel",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXMenu",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXFileChooser",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXFileChooser.ChooserLocations",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXToggle",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXSplitPane",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXMenuItem",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXTextField",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXToggleButton",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXCheckBox",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXLayer",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXLayer.Easing",
			"packageName": "laevatain.component",
			"type": "Enum"
		},
		{
			"name": "ARXLayer.Shadow",
			"packageName": "laevatain.component",
			"type": "Enum"
		},
		{
			"name": "ARXLabel",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXRadioButtonMenuItem",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXCheckBoxMenuItem",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXWrapLabel",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXDivider",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXButton",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXButton.Variant",
			"packageName": "laevatain.component",
			"type": "Enum"
		},
		{
			"name": "ARXPanel",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXTextArea",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXPopup",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXPopup.Animation",
			"packageName": "laevatain.component",
			"type": "Enum"
		},
		{
			"name": "ARXPopup.Shadow",
			"packageName": "laevatain.component",
			"type": "Enum"
		},
		{
			"name": "ARXPopup.Side",
			"packageName": "laevatain.component",
			"type": "Enum"
		},
		{
			"name": "ARXSpinner",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXDialog",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXCheckBoxUI",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXList",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXSearchField",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXToast",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXToast.DetailProvider",
			"packageName": "laevatain.component",
			"type": "Functional"
		},
		{
			"name": "ARXToast.DetailSnapshot",
			"packageName": "laevatain.component",
			"type": "Record"
		},
		{
			"name": "ARXToast.Detail",
			"packageName": "laevatain.component",
			"type": "Record"
		},
		{
			"name": "ARXToast.Detail.State",
			"packageName": "laevatain.component",
			"type": "Enum"
		},
		{
			"name": "ARXToast.Severity",
			"packageName": "laevatain.component",
			"type": "Enum"
		},
		{
			"name": "ARXToast.Display",
			"packageName": "laevatain.component",
			"type": "Enum"
		},
		{
			"name": "ARXToast.Corner",
			"packageName": "laevatain.component",
			"type": "Enum"
		},
		{
			"name": "ARXScrollPane",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXCalendar",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXContextMenu",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXContextMenu.RadioEntry",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXContextMenu.CheckEntry",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXContextMenu.MenuEntry",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXContextMenu.Entry",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXTabPanel",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXComboBox",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "ARXMultiComboBox",
			"packageName": "laevatain.component",
			"type": "Class"
		},
		{
			"name": "Ime",
			"packageName": "laevatain.util",
			"type": "Class"
		},
		{
			"name": "ThemedColor",
			"packageName": "laevatain.util",
			"type": "Class"
		},
		{
			"name": "PeriodicGc",
			"packageName": "laevatain.util",
			"type": "Class"
		},
		{
			"name": "AutoFont",
			"packageName": "laevatain.util",
			"type": "Class"
		},
		{
			"name": "Colors",
			"packageName": "laevatain.util",
			"type": "Class"
		},
		{
			"name": "SingleInstance",
			"packageName": "laevatain.util",
			"type": "Class"
		},
		{
			"name": "Language",
			"packageName": "laevatain.util",
			"type": "Class"
		},
		{
			"name": "Language.Supported",
			"packageName": "laevatain.util",
			"type": "Record"
		},
		{
			"name": "CheckThreadViolationRepaintManager",
			"packageName": "laevatain.util",
			"type": "Class"
		},
		{
			"name": "OpaquePainting",
			"packageName": "laevatain.util",
			"type": "Class"
		},
		{
			"name": "InspectorSupport",
			"packageName": "laevatain.util",
			"type": "Class"
		}
	]
}