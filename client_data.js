(function() {
    var exportClientDataAction = new Action({
        id: "export_client_data",
        name: "Export Animation Client Data",
        icon: "timer",
        description: "Export a file containg the movespeed data",
        category: "file",
        click: async function() {
            let formResult = await collectClientData();
            if (!formResult) {
                return;
            }
            exportFile(formResult);
        },
    });

    function isCategory(anim, category) {
        if (Array.isArray(category)) {
            for (let cat of category) {
                if (isCategory(anim, cat)) {
                    return true;
                }
            }
        } else if (anim.name.toLowerCase().includes(category) && !anim.name.toLowerCase().includes("demo")) {
            return true;
        }
        return false;
    }

    const REGEX = /(?:query|q)\.anim_time\s*\*\s*([0-9]+)\s*\*\s*(-?\d*\.?\d+)/i;

    function readBlocksPerSecond(animation) {
        for (let animator of Object.values(animation.animators??{})) {
            for (let keyframe of animator.keyframes??[]) {
                if (keyframe.channel !== 'position') {
                    continue;
                }
                for (let point of keyframe.data_points??[]) {
                    let match = String(point.z).match(REGEX);
                    if (match) {
                        if (match.length == 3) {
                            return parseFloat(match[1] / 16) * Math.abs(parseFloat(match[2]));
                        }
                        return Math.abs(parseFloat(match[1]));
                    }
                }
            }
        }
    }

    function findDemoValue(name) {
        let demo = Animation.all.find(a => a.name.toLowerCase().includes(name + "speeddemo"));
        if (typeof demo === "undefined") {
            return;
        }
        let bps = readBlocksPerSecond(demo);
        if (typeof bps === "undefined") {

        } else {
            return bps;
        }
    }

    function collectBpsValues() {
	    const animations = Animation.all.slice();
	    let entries = [];
	    animations.forEach(anim => {
            if (isCategory(anim, ["run", "sprint"])) {
                let bps = findDemoValue("run");
                if (typeof bps === "number") {
                    entries[anim.uuid] = bps;
                }
            } else if (isCategory(anim, "walk")) {
                let bps = findDemoValue("walk");
                if (typeof bps === "number") {
                    entries[anim.uuid] = bps;
                }
            } else if (isCategory(anim, "fly_fast")) {
                let bps = findDemoValue("fly_fast");
                if (typeof bps === "number") {
                    entries[anim.uuid] = bps;
                }
            } else if (isCategory(anim, "fly")) {
                let bps = findDemoValue("fly");
                if (typeof bps === "number") {
                    entries[anim.uuid] = bps;
                }
            } else if (isCategory(anim, "swim_fast")) {
                let bps = findDemoValue("swim_fast");
                if (typeof bps === "number") {
                    entries[anim.uuid] = bps;
                }
            } else if (isCategory(anim, "swim")) {
                let bps = findDemoValue("swim");
                if (typeof bps === "number") {
                    entries[anim.uuid] = bps;
                }
            }
	    });
	    return entries;
    }

    function exportFile(formResult) {
        if (!Object.entries(formResult).length) {
            Blockbench.showQuickMessage('Nothing to export', 2500);
            return;
        }
        let output = {"animations": {}};
        for (let anim of Animation.all) {
            if (anim.uuid in formResult) {
                output.animations[anim.name] = {"blocks_per_second": parseFloat(formResult[anim.uuid + "_input"])};
            }
        }
        Blockbench.export({
            type : 'F&A Animation Client Data (.json)',
            extensions: ['json'],
            savetype: 'json',
            name: Project.geometry_name,
            content: JSON.stringify(output, null, 2),
            resource_id: 'animation_client_data'
        });
    }


	async function collectClientData() {
	    let collected = collectBpsValues(); //{anim: value}
	    let options = Object.fromEntries(Object.entries(Animation.all).map(([k,v ]) => [v.uuid, v.name]));
	    let form = {};
	    let i = 0;
	    for (let [animUUid, value] of Object.entries(collected)) {
	        form[animUUid] = {
                label: 'Animation',
                type: 'select',
                value: animUUid,
                options: options
            };
	        form[animUUid + "_input"] = {
                label: 'Value',
                type: 'input',
                value: value
            };
            form['bar_' + i] = '_';
            i++;
	    }
        return await new Promise(resolve => {
            new Dialog({
                id: 'placeholder_dialog',
                title: 'Select animation run values',
                lines: ["See internal documentation for usage guide"],
                form: form,
                onConfirm(result) {
                    resolve(result);
                },
                onCancel() {
                    resolve(false);
                }
            }).show();
        });
    }
    
    Plugin.register('client_data', {
        title: 'Client Data',
        author: 'Catnip',
        icon: 'fa-cubes',
        description: 'Export additional animation information for F&A mobs',
        tags: ["Minecraft: Java Edition"],
        version: '1.0.1',
        variant: 'desktop',
    
        onload() {
            MenuBar.addAction(exportClientDataAction, 'file.export');
        },
        onunload() {
            exportClientDataAction.delete();
        },
        oninstall() {},
        onuninstall() {}
    });
})();