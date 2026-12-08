(function() {
	let catdogCodec, catdogFormat, exportAction;

	function cloneSafe(obj, fallback = null) {
		if (obj === undefined || obj === null) return fallback;
		try {
			return JSON.parse(JSON.stringify(obj));
		} catch (e) {
			return fallback;
		}
	}

	function serializeCube(cube) {
		const faces = {};
		if (cube.faces) {
			for (const key in cube.faces) {
				const f = cube.faces[key];
				if (!f) continue;
				faces[key] = {
					uv: cloneSafe(f.uv, [0, 0, 0, 0]),
					texture: f.texture !== undefined ? f.texture : null,
					enabled: f.enabled !== false,
					rotation: f.rotation || 0
				};
			}
		}

		return {
			name: cube.name,
			from: cloneSafe(cube.from, [0, 0, 0]),
			to: cloneSafe(cube.to, [1, 1, 1]),
			rotation: cloneSafe(cube.rotation, [0, 0, 0]),
			origin: cloneSafe(cube.origin, [0, 0, 0]),
			inflate: cube.inflate || 0,
			box_uv: !!cube.box_uv,
			uv_offset: cloneSafe(cube.uv_offset, [0, 0]),
			autouv: cube.autouv || 0,
			visibility: cube.visibility !== false,
			faces
		};
	}

	function serializeMesh(mesh) {
		const facesExport = {};
		if (mesh.faces) {
			for (const fKey in mesh.faces) {
				const face = mesh.faces[fKey];
				if (!face) continue;
				facesExport[fKey] = {
					vertices: Array.isArray(face.vertices) ? face.vertices.slice() : [],
					uv: cloneSafe(face.uv, {}),
					texture: face.texture !== undefined ? face.texture : null
				};
			}
		}

		return {
			name: mesh.name,
			origin: cloneSafe(mesh.origin, [0, 0, 0]),
			rotation: cloneSafe(mesh.rotation, [0, 0, 0]),
			visibility: mesh.visibility !== false,
			vertices: cloneSafe(mesh.vertices, {}),
			faces: facesExport
		};
	}

	function serializeBone(group) {
		const bone = {
			name: group.name,
			pivot: cloneSafe(group.origin, [0, 0, 0]),
			rotation: cloneSafe(group.rotation, [0, 0, 0]),
			visibility: group.visibility !== false,
			cubes: [],
			meshes: [],
			children: []
		};

		(group.children || []).forEach(child => {
			if (child instanceof Cube) {
				bone.cubes.push(serializeCube(child));
			} else if (child instanceof Mesh) {
				bone.meshes.push(serializeMesh(child));
			} else if (child instanceof Group) {
				bone.children.push(serializeBone(child));
			}
		});

		return bone;
	}

	function restoreCube(c, parentGroup) {
		const cube = new Cube({
			name: c.name,
			from: c.from || [0, 0, 0],
			to: c.to || [1, 1, 1],
			rotation: c.rotation || [0, 0, 0],
			origin: c.origin || [0, 0, 0],
			inflate: c.inflate || 0,
			box_uv: !!c.box_uv,
			uv_offset: c.uv_offset || [0, 0],
			autouv: c.autouv || 0,
			visibility: c.visibility !== false
		});

		if (c.faces) {
			cube.extend({ faces: c.faces });
		}

		if (parentGroup) {
			cube.addTo(parentGroup);
		}
		cube.init();
		return cube;
	}

	function restoreMesh(m, parentGroup) {
		const mesh = new Mesh({
			name: m.name,
			origin: m.origin || [0, 0, 0],
			rotation: m.rotation || [0, 0, 0],
			vertices: m.vertices || {},
			visibility: m.visibility !== false
		});

		if (m.faces) {
			for (const fKey in m.faces) {
				const fData = m.faces[fKey];
				const face = new MeshFace(mesh, fData.vertices || []);
				if (fData.uv) face.uv = cloneSafe(fData.uv, {});
				if (fData.texture !== undefined) face.texture = fData.texture;
				mesh.faces[fKey] = face;
			}
		}

		if (parentGroup) {
			mesh.addTo(parentGroup);
		}
		mesh.init();
		return mesh;
	}

	function restoreBone(boneData, parentGroup) {
		const group = new Group({
			name: boneData.name,
			origin: boneData.pivot || [0, 0, 0],
			rotation: boneData.rotation || [0, 0, 0],
			visibility: boneData.visibility !== false
		}).init();

		if (parentGroup) {
			group.addTo(parentGroup);
		}

		(boneData.cubes || []).forEach(c => restoreCube(c, group));
		(boneData.meshes || []).forEach(m => restoreMesh(m, group));
		(boneData.children || []).forEach(child => restoreBone(child, group));

		return group;
	}

	BBPlugin.register('catdog', {
		title: 'CatDog Universal Format',
		author: 'Matheus Domingues Moreira Dionísio',
		description: 'Hybrid (.catdog) format combining cubes, meshes, bone rigging, and animations for blocks, items, and entities.',
		icon: 'pets',
		version: '1.0.0',
		variant: 'both',
		min_version: '4.10.0',
		tags: ['Minecraft'],
		await_loading: false,

		onload() {
			catdogCodec = new Codec('catdog_codec', {
				name: 'CatDog Model (.catdog)',
				extension: 'catdog',
				remember: true,
				support_partial_export: true,
				load_filter: {
					type: 'json',
					extensions: ['catdog']
				},

				compile() {
					const model = {
						format_version: '1.0.0',
						engine: 'CatDog',
						meta: {
							texture_width: Project.texture_width || 64,
							texture_height: Project.texture_height || 64,
							display: Project.display_settings ? cloneSafe(Project.display_settings, {}) : {}
						},
						textures: [],
						bones: [],
						root_cubes: [],
						root_meshes: [],
						animations: {}
					};

					if (Array.isArray(Texture.all)) {
						Texture.all.forEach(tex => {
							model.textures.push({
								name: tex.name,
								id: tex.id,
								source: tex.source || null
							});
						});
					}

					(Outliner.root || []).forEach(node => {
						if (node instanceof Group) {
							model.bones.push(serializeBone(node));
						} else if (node instanceof Cube) {
							model.root_cubes.push(serializeCube(node));
						} else if (node instanceof Mesh) {
							model.root_meshes.push(serializeMesh(node));
						}
					});

					if (typeof Animator !== 'undefined' && Array.isArray(Animator.animations)) {
						Animator.animations.forEach(anim => {
							const animData = {
								loop: anim.loop,
								override: anim.override,
								length: anim.length,
								snappiness: anim.snappiness,
								bones: {}
							};

							if (anim.animators) {
								for (const uuid in anim.animators) {
									const boneAnimator = anim.animators[uuid];
									if (boneAnimator instanceof BoneAnimator) {
										const channels = {};
										['rotation', 'position', 'scale'].forEach(channel => {
											if (Array.isArray(boneAnimator[channel]) && boneAnimator[channel].length > 0) {
												channels[channel] = boneAnimator[channel].map(kf => ({
													time: kf.time,
													interpolation: kf.interpolation,
													data_points: cloneSafe(kf.data_points, [])
												}));
											}
										});
										animData.bones[boneAnimator.name] = channels;
									}
								}
							}

							model.animations[anim.name] = animData;
						});
					}

					return JSON.stringify(model, null, 2);
				},

				parse(content, path) {
					const data = JSON.parse(content);

					if (typeof newProject === 'function' && !Project) {
						newProject(catdogFormat);
					}

					if (Project) {
						Project.texture_width = data.meta?.texture_width || 64;
						Project.texture_height = data.meta?.texture_height || 64;

						if (data.meta?.display) {
							Project.display_settings = cloneSafe(data.meta.display, {});
						}
					}

					(data.textures || []).forEach(t => {
						if (t.source && typeof t.source === 'string' && t.source.startsWith('data:image')) {
							const alreadyExists = Array.isArray(Texture.all) && Texture.all.some(tex => tex.name === t.name);
							if (!alreadyExists) {
								const tex = new Texture({ name: t.name, id: t.id });
								tex.fromDataURL(t.source);
								tex.add(false);
							}
						}
					});

					(data.bones || []).forEach(bone => restoreBone(bone, null));
					(data.root_cubes || []).forEach(c => restoreCube(c, null));
					(data.root_meshes || []).forEach(m => restoreMesh(m, null));

					if (data.animations && typeof Animation !== 'undefined') {
						for (const animName in data.animations) {
							const aData = data.animations[animName];
							const anim = new Animation({
								name: animName,
								loop: aData.loop || 'once',
								override: !!aData.override,
								length: aData.length || 1.0,
								snappiness: aData.snappiness || 0
							}).add(false);

							if (aData.bones) {
								for (const boneName in aData.bones) {
									const targetGroup = Array.isArray(Group.all)
										? Group.all.find(g => g.name === boneName)
										: null;

									if (targetGroup && typeof anim.getBoneAnimator === 'function') {
										const boneAnimator = anim.getBoneAnimator(targetGroup);
										const channels = aData.bones[boneName];

										['rotation', 'position', 'scale'].forEach(channel => {
											if (Array.isArray(channels[channel])) {
												channels[channel].forEach(kfData => {
													boneAnimator.addKeyframe({
														channel,
														time: kfData.time,
														interpolation: kfData.interpolation || 'linear',
														data_points: cloneSafe(kfData.data_points, [])
													});
												});
											}
										});
									}
								}
							}
						}
					}

					if (typeof Canvas !== 'undefined' && typeof Canvas.updateAll === 'function') {
						Canvas.updateAll();
					}
				}
			});

			catdogFormat = new ModelFormat({
				id: 'catdog_universal',
				name: 'CatDog Universal',
				description: 'Hybrid format (OBJ + GeckoLib + JSON + Java Entity) for blocks, items, and entities.',
				icon: 'pets',
				codec: catdogCodec,
				category: 'minecraft',
				box_uv: true,
				optional_box_uv: true,
				single_texture: false,
				per_group_texture: true,
				bone_rig: true,
				rotate_cubes: true,
				meshes: true,
				animation_mode: true,
				display_mode: true,
				centered_grid: true,
				java_cube_values: true
			});

			catdogCodec.format = catdogFormat;

			exportAction = new Action('export_catdog_model', {
				name: 'Export CatDog Model (.catdog)',
				icon: 'pets',
				condition: () => Format && Format.id === 'catdog_universal',
				click() {
					catdogCodec.export();
				}
			});

			MenuBar.addAction(exportAction, 'file.export');
		},

		onunload() {
			if (exportAction) {
				exportAction.delete();
				exportAction = null;
			}
			if (catdogFormat) {
				catdogFormat.delete();
				catdogFormat = null;
			}
			if (catdogCodec) {
				catdogCodec.delete();
				catdogCodec = null;
			}
		}
	});
})();
