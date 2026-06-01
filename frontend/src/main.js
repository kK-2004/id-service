import { createApp, computed, onMounted, ref } from "vue";
import "./style.css";

createApp({
  setup() {
    const adminToken = ref(localStorage.getItem("adminToken") || "dev-admin-token");
    const projects = ref([]);
    const selectedCode = ref("");
    const segments = ref([]);
    const credentials = ref([]);
    const secretNotice = ref("");
    const error = ref("");
    const newProject = ref({ projectCode: "", projectName: "", remark: "" });
    const newSegment = ref({ bizTag: "default", initialValue: 0, step: 1000 });
    const selectedProject = computed(() => projects.value.find((p) => p.projectCode === selectedCode.value));

    async function api(path, options = {}) {
      error.value = "";
      localStorage.setItem("adminToken", adminToken.value);
      const res = await fetch(path, {
        ...options,
        headers: {
          "Content-Type": "application/json",
          "X-Admin-Token": adminToken.value,
          ...(options.headers || {})
        }
      });
      const json = await res.json();
      if (!res.ok || json.success !== true) throw new Error(json.message || "请求失败");
      return json.data;
    }

    async function loadProjects() {
      try {
        projects.value = await api("/api/admin/projects");
        if (!selectedCode.value && projects.value.length) await selectProject(projects.value[0].projectCode);
      } catch (e) {
        error.value = e.message;
      }
    }

    async function selectProject(code) {
      selectedCode.value = code;
      segments.value = await api(`/api/admin/projects/${code}/segments`);
      credentials.value = await api(`/api/admin/projects/${code}/credentials`);
    }

    async function createProject() {
      try {
        await api("/api/admin/projects", { method: "POST", body: JSON.stringify(newProject.value) });
        newProject.value = { projectCode: "", projectName: "", remark: "" };
        await loadProjects();
      } catch (e) {
        error.value = e.message;
      }
    }

    async function saveSegment() {
      try {
        await api(`/api/admin/projects/${selectedCode.value}/segments`, {
          method: "POST",
          body: JSON.stringify(newSegment.value)
        });
        await selectProject(selectedCode.value);
      } catch (e) {
        error.value = e.message;
      }
    }

    async function createCredential() {
      try {
        const data = await api(`/api/admin/projects/${selectedCode.value}/credentials`, {
          method: "POST",
          body: "{}"
        });
        secretNotice.value = `appKey=${data.appKey} appSecret=${data.appSecret}`;
        await selectProject(selectedCode.value);
      } catch (e) {
        error.value = e.message;
      }
    }

    onMounted(loadProjects);
    return {
      adminToken,
      projects,
      selectedCode,
      selectedProject,
      segments,
      credentials,
      secretNotice,
      error,
      newProject,
      newSegment,
      loadProjects,
      selectProject,
      createProject,
      saveSegment,
      createCredential
    };
  },
  template: `
    <header>
      <h1>ID 发号系统</h1>
      <div class="row">
        <input class="token" v-model="adminToken" placeholder="管理 Token" />
        <button class="secondary" @click="loadProjects">刷新</button>
      </div>
    </header>
    <main>
      <aside>
        <h2>项目</h2>
        <div class="list">
          <button v-for="p in projects" :key="p.projectCode" :class="{ active: p.projectCode === selectedCode }" @click="selectProject(p.projectCode)">
            {{ p.projectName }} / {{ p.projectCode }}
          </button>
        </div>
        <h3>创建项目</h3>
        <label>项目编码</label><input v-model="newProject.projectCode" />
        <label>项目名称</label><input v-model="newProject.projectName" />
        <label>备注</label><textarea v-model="newProject.remark"></textarea>
        <p><button @click="createProject">创建</button></p>
        <p class="error" v-if="error">{{ error }}</p>
      </aside>
      <section v-if="selectedProject">
        <h2>{{ selectedProject.projectName }}</h2>
        <p>模式：号段模式 / 状态：{{ selectedProject.status }}</p>
        <h3>号段配置</h3>
        <div class="row">
          <input v-model="newSegment.bizTag" placeholder="bizTag" />
          <input v-model.number="newSegment.initialValue" type="number" placeholder="initialValue" />
          <input v-model.number="newSegment.step" type="number" placeholder="step" />
          <button @click="saveSegment">保存号段</button>
        </div>
        <table>
          <thead><tr><th>bizTag</th><th>当前最大值</th><th>步长</th></tr></thead>
          <tbody><tr v-for="s in segments" :key="s.bizTag"><td>{{ s.bizTag }}</td><td>{{ s.maxId }}</td><td>{{ s.step }}</td></tr></tbody>
        </table>
        <h3>SDK 凭证</h3>
        <button @click="createCredential">创建凭证</button>
        <div class="notice" v-if="secretNotice">{{ secretNotice }}</div>
        <table>
          <thead><tr><th>appKey</th><th>状态</th><th>创建时间</th></tr></thead>
          <tbody><tr v-for="c in credentials" :key="c.appKey"><td>{{ c.appKey }}</td><td>{{ c.status }}</td><td>{{ c.createdAt }}</td></tr></tbody>
        </table>
      </section>
      <section v-else>
        <h2>请选择或创建项目</h2>
      </section>
    </main>
  `
}).mount("#app");
